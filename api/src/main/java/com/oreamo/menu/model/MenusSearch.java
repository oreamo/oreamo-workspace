package com.oreamo.menu.model;

import java.util.List;

import com.oreamo.common.model.Pagination;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MenusSearch extends Pagination {

    @Schema(description = "Menu Id")
    private String menuId;

    @Schema(description = "Menu Ids")
    private List<String> menuIds;

    @Schema(description = "Parent Menu Id", hidden = true)
    private String parentMenuId;

    @Schema(description = "Action Code", hidden = true)
    private String actionCode;

    @Schema(description = "Menu Name")
    private String menuName;

    @Schema(description = "Menu Type", example = "GRP_NAV")
    private String menuType;

    @Schema(description = "Whether the data is enabled", example = "true")
    private Boolean isEnabled;

    public static MenusSearch ofEnabledActionCode(String actionCode) {
        return MenusSearch.builder().actionCode(actionCode).isEnabled(true).build();
    }

    public static MenusSearch ofParentMenuId(String parentMenuId) {
        return MenusSearch.builder().parentMenuId(parentMenuId).build();
    }

    public static MenusSearch ofMenuIds(List<String> menuIds) {
        return MenusSearch.builder().menuIds(menuIds).build();
    }
}
