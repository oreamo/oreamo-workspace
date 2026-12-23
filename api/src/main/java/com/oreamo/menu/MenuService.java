package com.oreamo.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.github.pagehelper.Page;
import com.oreamo.authority.ActionProvider;
import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.menu.model.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;

    private final ActionProvider actionProvider;

    @Transactional(readOnly = true)
    public Page<Menu> getMenus(MenusSearch menusSearch) {
        menusSearch.validatePageable();
        return menuRepository.selectMenus(menusSearch);
    }

    @Transactional(readOnly = true)
    public Menu getMenu(MenuSearch menuSearch) {
        Optional<Menu> foundMenu = menuRepository.selectMenu(menuSearch);

        return foundMenu.orElseThrow(() ->
                new RestException(TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Menu.Label.MENU));
    }

    @Transactional(readOnly = true)
    public List<MenuTreeNode> getMenuTree(MenuTreeNodeSearch menuTreeNodeSearch) {
        if (!menuTreeNodeSearch.hasAccessibleActions()) {
            return List.of();
        }

        List<MenuTreeNode> menus = menuRepository.selectMenuTreeNodes(menuTreeNodeSearch);

        Map<String, MenuTreeNode> map = menus.stream().collect(Collectors.toMap(MenuTreeNode::getMenuId, menu -> menu));

        List<MenuTreeNode> roots = new ArrayList<>();
        for (MenuTreeNode menu : menus) {
            if (Objects.isNull(menu.getParentMenuId())) {
                roots.add(menu);
            } else {
                MenuTreeNode parent = map.get(menu.getParentMenuId());
                if (Objects.nonNull(parent)) {
                    if (Objects.isNull(parent.getSubMenus())) {
                        parent.setSubMenus(new ArrayList<>());
                    }
                    parent.getSubMenus().add(menu);
                }
            }
        }

        return roots;
    }

    @Transactional
    public Menu saveMenu(MenuSave menuSave) {
        MenuSearch menuSearch = MenuSearch.ofMenuId(menuSave.getMenuId());
        Optional<Menu> existingMenu = menuRepository.selectMenu(menuSearch);
        if (existingMenu.isPresent()) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Menu.Label.MENU,
                    menuSave.getMenuId());
        }

        if (menuSave.hasParentMenu()) {
            validateParentMenuEnabled(menuSave.getParentMenuId());
        }

        validateAccessAction(menuSave.getActionCode());
        validateActionEnabled(menuSave.getActionCode());

        int createdCount = menuRepository.insertMenu(menuSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        Optional<Menu> foundMenu = menuRepository.selectMenu(menuSearch);

        return foundMenu.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public void updateMenu(MenuUpdate menuUpdate) {
        MenuSearch menuSearch = MenuSearch.ofMenuId(menuUpdate.getMenuId());
        Menu menu = getMenu(menuSearch);
        if (menu.isRestoring(menuUpdate.getIsEnabled()) && menu.hasParentMenu()) {
            validateParentMenuEnabled(menu.getParentMenuId());
        }

        validateAccessAction(menuUpdate.getActionCode());

        if (Boolean.TRUE.equals(menuUpdate.getIsEnabled())) {
            String nextActionCode =
                    Optional.ofNullable(menuUpdate.getActionCode()).orElse(menu.getActionCode());
            validateActionEnabled(nextActionCode);
        }

        int updatedMenuCount = menuRepository.updateMenu(menuUpdate);
        if (updatedMenuCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        if (menu.isDeleting(menuUpdate.getIsEnabled())) {
            deleteSubMenus(menu.getMenuId(), menuUpdate.getAuthor());
        }
    }

    @Transactional
    public void deleteMenu(MenuDelete menuDelete) {
        MenuSearch menuSearch = MenuSearch.ofMenuId(menuDelete.getMenuId());
        Menu menu = getMenu(menuSearch);
        if (!menu.isEnabled()) {
            return;
        }

        menu.delete();

        MenuUpdate menuUpdate = MenuUpdate.ofDelete(menuDelete);
        int deletedCount = menuRepository.updateMenu(menuUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }

        deleteSubMenus(menu.getMenuId(), menuDelete.getAuthor());
    }

    @Transactional
    public void operateMenus(MenuOperate menuOperate) {
        if (menuOperate.hasDeleteTargets()) {
            menuOperate.getMenuDeletes().forEach(this::deleteMenu);
        }

        if (menuOperate.hasUpdateTargets()) {
            Map<String, String> parentMenuIdsOfUpdateMenus = getParentMenuIds(menuOperate.getUpdateMenuIds());

            menuOperate
                    .getMenuUpdatesSortedByHierarchy(parentMenuIdsOfUpdateMenus)
                    .forEach(this::updateMenu);
        }

        if (menuOperate.hasSaveTargets()) {
            menuOperate.getMenuSavesSortedByHierarchy().forEach(this::saveMenu);
        }
    }

    private void deleteSubMenus(String menuId, String author) {
        MenusSearch subMenusSearch = MenusSearch.ofParentMenuId(menuId);
        List<Menu> subMenus = menuRepository.selectMenus(subMenusSearch);
        subMenus.forEach(subMenu -> {
            if (subMenu.isEnabled()) {
                subMenu.delete();

                MenuDelete subMenuDelete = MenuDelete.builder()
                        .menuId(subMenu.getMenuId())
                        .author(author)
                        .build();
                MenuUpdate subMenuUpdate = MenuUpdate.ofDelete(subMenuDelete);
                int deletedCount = menuRepository.updateMenu(subMenuUpdate);
                if (deletedCount == 0) {
                    throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
                }
            }
            deleteSubMenus(subMenu.getMenuId(), author);
        });
    }

    private Map<String, String> getParentMenuIds(List<String> menuIds) {
        MenusSearch menusSearch = MenusSearch.ofMenuIds(menuIds);
        List<Menu> menus = menuRepository.selectMenus(menusSearch);

        return menus.stream()
                .collect(
                        HashMap::new,
                        (map, menu) -> map.put(menu.getMenuId(), menu.getParentMenuId()),
                        HashMap::putAll);
    }

    private Action getAction(String actionCode) {
        ActionSearch actionSearch = ActionSearch.ofActionCode(actionCode);
        Optional<Action> foundAction = actionProvider.findAction(actionSearch);

        return foundAction.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ACTION));
    }

    private void validateAccessAction(String actionCode) {
        if (!StringUtils.hasText(actionCode)) {
            return;
        }

        Action action = getAction(actionCode);

        if (!action.isAccess()) {
            throw new RestException(TranslationKey.Menu.Message.MENU_ACTION_FAILURE_BY_NON_ACCESS_ACTION);
        }
    }

    private void validateActionEnabled(String actionCode) {
        if (!StringUtils.hasText(actionCode)) {
            return;
        }

        Action action = getAction(actionCode);

        if (!action.isEnabled()) {
            throw new RestException(TranslationKey.Menu.Message.MENU_ACTION_FAILURE_BY_DELETED_ACTION);
        }
    }

    private void validateParentMenuEnabled(String parentMenuId) {
        MenuSearch parentMenuSearch = MenuSearch.ofMenuId(parentMenuId);
        Menu parentMenu = getMenu(parentMenuSearch);

        if (!parentMenu.isEnabled()) {
            throw new RestException(TranslationKey.Menu.Message.MENU_USE_FAILURE_BY_DELETED_PARENT_MENU);
        }
    }
}
