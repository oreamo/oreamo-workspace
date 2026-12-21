package com.oreamo.menu.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MenuUpdate extends OperationAuthor {

    @Schema(description = "Menu ID")
    @NotBlank(message = TranslationKey.Menu.Label.MENU_ID)
    private String menuId;

    @Schema(description = "Menu Name")
    @NotBlank(message = TranslationKey.Menu.Label.MENU_NAME)
    @Size(min = 1, max = 100, message = TranslationKey.Menu.Label.MENU_NAME)
    private String menuName;

    @Schema(description = "Icon Name")
    @Size(max = 50, message = TranslationKey.Menu.Label.ICON_NAME)
    private String iconName;

    @Schema(description = "Action Code")
    private String actionCode;

    @Schema(description = "Whether the data is used")
    @NotNull(message = TranslationKey.Common.Label.IS_USED)
    private Boolean isUsed;

    @JsonIgnore
    private boolean usedOnly;

    public static MenuUpdate ofIsUsed(String menuId, Boolean isUsed, String author) {
        MenuUpdate menuUpdate = new MenuUpdate();
        menuUpdate.setMenuId(menuId);
        menuUpdate.setIsUsed(isUsed);
        menuUpdate.setUsedOnly(true);
        menuUpdate.setAuthor(author);
        return menuUpdate;
    }
}
