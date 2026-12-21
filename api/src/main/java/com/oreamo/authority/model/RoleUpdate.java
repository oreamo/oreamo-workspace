package com.oreamo.authority.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdate extends OperationAuthor {

    @Schema(description = "Role Code", example = "ROLE_PROJECT_DEVELOPER")
    @NotBlank(message = TranslationKey.Authority.Label.ROLE_CODE)
    private String roleCode;

    @Schema(description = "Role Name")
    @NotBlank(message = TranslationKey.Authority.Label.ROLE_NAME)
    private String roleName;

    @Schema(description = "Sort Order")
    @NotNull(message = TranslationKey.Common.Label.SORT_ORDER)
    @Min(value = 1, message = TranslationKey.Common.Label.SORT_ORDER)
    private Integer sortOrder;

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    @JsonIgnore
    private boolean enabledOnly;

    public static RoleUpdate ofIsEnabled(String roleCode, Boolean isEnabled, String author) {
        return RoleUpdate.builder()
                .roleCode(roleCode)
                .isEnabled(isEnabled)
                .enabledOnly(true)
                .author(author)
                .build();
    }
}
