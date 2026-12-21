package com.oreamo.menu.model;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import com.oreamo.common.model.OperationAuthor;

import org.springframework.util.CollectionUtils;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MenuOperate extends OperationAuthor {

    @Valid
    private List<MenuSave> menuSaves;

    @Valid
    private List<MenuUpdate> menuUpdates;

    @Valid
    private List<MenuArchive> menuArchives;

    public boolean hasSaveTargets() {
        return !CollectionUtils.isEmpty(menuSaves);
    }

    public boolean hasUpdateTargets() {
        return !CollectionUtils.isEmpty(menuUpdates);
    }

    public boolean hasArchiveTargets() {
        return !CollectionUtils.isEmpty(menuArchives);
    }

    public List<String> getArchiveMenuIds() {
        return menuArchives.stream().map(MenuArchive::getMenuId).collect(Collectors.toList());
    }

    public List<String> getUpdateMenuIds() {
        return menuUpdates.stream().map(MenuUpdate::getMenuId).collect(Collectors.toList());
    }

    public List<MenuSave> getMenuSavesSortedByHierarchy() {
        Map<String, String> parentMenuIdByMenuId = menuSaves.stream()
                .collect(
                        HashMap::new,
                        (map, menuSave) -> map.put(menuSave.getMenuId(), menuSave.getParentMenuId()),
                        HashMap::putAll);

        return menuSaves.stream()
                .sorted(Comparator.comparingInt(
                        menuSave -> depthWithinBatch(menuSave.getMenuId(), parentMenuIdByMenuId)))
                .toList();
    }

    public List<MenuUpdate> getMenuUpdatesSortedByHierarchy(Map<String, String> parentMenuIdsOfUpdateMenus) {
        return menuUpdates.stream()
                .sorted(Comparator.comparingInt(
                        menuUpdate -> depthWithinBatch(menuUpdate.getMenuId(), parentMenuIdsOfUpdateMenus)))
                .toList();
    }

    public List<MenuArchive> getMenuArchivesSortedByHierarchy(Map<String, String> parentMenuIdsOfArchiveMenus) {
        return menuArchives.stream()
                .sorted(Comparator.comparingInt((MenuArchive menuArchive) ->
                                depthWithinBatch(menuArchive.getMenuId(), parentMenuIdsOfArchiveMenus))
                        .reversed())
                .toList();
    }

    @Override
    public void setAuthor(String author) {
        super.setAuthor(author);

        if (hasSaveTargets()) {
            menuSaves.forEach(menuSave -> menuSave.setAuthor(author));
        }

        if (hasUpdateTargets()) {
            menuUpdates.forEach(menuUpdate -> menuUpdate.setAuthor(author));
        }

        if (hasArchiveTargets()) {
            menuArchives.forEach(menuArchive -> menuArchive.setAuthor(author));
        }
    }

    private int depthWithinBatch(String menuId, Map<String, String> parentMenuIdByMenuId) {
        int depth = 0;
        String parentMenuId = parentMenuIdByMenuId.get(menuId);
        while (parentMenuId != null && parentMenuIdByMenuId.containsKey(parentMenuId)) {
            depth++;
            parentMenuId = parentMenuIdByMenuId.get(parentMenuId);
        }
        return depth;
    }
}
