package com.oreamo.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.github.pagehelper.Page;
import com.oreamo.authority.ActionService;
import com.oreamo.authority.model.Action;
import com.oreamo.authority.model.ActionSearch;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.menu.model.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;

    private final ActionService actionService;

    @Transactional(readOnly = true)
    public Page<Menu> getMenus(MenusSearch menusSearch) {
        menusSearch.validatePageable();
        return menuRepository.selectMenus(menusSearch);
    }

    @Transactional(readOnly = true)
    public Menu getMenu(MenuSearch menuSearch) {
        return menuRepository
                .selectMenu(menuSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Menu.Label.MENU));
    }

    @Transactional(readOnly = true)
    public List<MenuTreeNode> getMenuTree(String roleCode) {
        List<String> grantedActionCodes =
                actionService.getRoleActions(ActionsSearch.ofEnabledRoleCode(roleCode)).stream()
                        .map(RoleAction::getActionCode)
                        .toList();
        if (CollectionUtils.isEmpty(grantedActionCodes)) {
            return List.of();
        }

        List<MenuTreeNode> menus = menuRepository.selectMenuTreeNodes(grantedActionCodes);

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
        if (menuRepository.existsMenu(menuSave.getMenuId())) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Menu.Label.MENU,
                    menuSave.getMenuId());
        }

        if (menuSave.hasParentMenu()) {
            validateParentMenuEnabled(menuSave.getParentMenuId());
        }

        validateAccessAction(menuSave.getActionCode());

        int createdCount = menuRepository.insertMenu(menuSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        MenuSearch menuSearch = MenuSearch.ofMenuId(menuSave.getMenuId());
        Optional<Menu> foundMenu = menuRepository.selectMenu(menuSearch);

        return foundMenu.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public void updateMenu(MenuUpdate menuUpdate) {
        MenuSearch menuSearch = MenuSearch.ofMenuId(menuUpdate.getMenuId());
        getMenu(menuSearch);

        validateAccessAction(menuUpdate.getActionCode());

        int updatedMenuCount = menuRepository.updateMenu(menuUpdate);
        if (updatedMenuCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }
    }

    @Transactional
    public void archiveMenu(MenuArchive menuArchive) {
        getMenu(MenuSearch.ofMenuId(menuArchive.getMenuId()));

        int archivedCount = menuRepository.archiveMenu(menuArchive);
        if (archivedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.ARCHIVE_FAILURE);
        }

        menuRepository.archiveSubMenusByMenuArchive(menuArchive);
    }

    @Transactional
    public void restoreMenu(MenuRestore menuRestore) {
        Menu menu = getMenu(MenuSearch.ofMenuId(menuRestore.getMenuId()));

        if (menu.hasParentMenu()) {
            validateParentMenuEnabled(menu.getParentMenuId());
        }

        int restoredCount = menuRepository.restoreMenu(menuRestore);
        if (restoredCount == 0) {
            throw new RestException(TranslationKey.Common.Message.RESTORE_FAILURE);
        }
    }

    @Transactional
    public void deleteMenu(MenuDelete menuDelete) {
        getMenu(MenuSearch.ofMenuId(menuDelete.getMenuId()));

        int deletedCount = menuRepository.deleteMenu(menuDelete);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }

        menuRepository.deleteSubMenusByMenuDelete(menuDelete);
    }

    @Transactional
    public void operateMenus(MenuOperate menuOperate) {
        if (menuOperate.hasArchiveTargets()) {
            Map<String, String> parentMenuIdsOfArchiveMenus = getParentMenuIds(menuOperate.getArchiveMenuIds());

            menuOperate
                    .getMenuArchivesSortedByHierarchy(parentMenuIdsOfArchiveMenus)
                    .forEach(this::archiveMenu);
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

    private Map<String, String> getParentMenuIds(List<String> menuIds) {
        MenusSearch menusSearch = MenusSearch.ofMenuIds(menuIds);
        List<Menu> menus = menuRepository.selectMenus(menusSearch);

        return menus.stream()
                .collect(
                        HashMap::new,
                        (map, menu) -> map.put(menu.getMenuId(), menu.getParentMenuId()),
                        HashMap::putAll);
    }

    private void validateAccessAction(String actionCode) {
        if (!StringUtils.hasText(actionCode)) {
            return;
        }

        Action action = actionService.getAction(ActionSearch.ofActionCode(actionCode));

        if (!action.isAccess()) {
            throw new RestException(TranslationKey.Menu.Message.MENU_ACTION_FAILURE_BY_NON_ACCESS_ACTION);
        }
    }

    private void validateParentMenuEnabled(String parentMenuId) {
        MenuSearch parentMenuSearch = MenuSearch.ofMenuId(parentMenuId);
        Menu parentMenu = getMenu(parentMenuSearch);

        if (!parentMenu.isEnabled()) {
            throw new RestException(TranslationKey.Menu.Message.MENU_ENABLE_FAILURE_BY_ARCHIVED_PARENT_MENU);
        }
    }
}
