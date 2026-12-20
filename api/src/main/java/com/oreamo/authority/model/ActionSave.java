package com.oreamo.authority.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ActionSave extends OperationAuthor {

    @Schema(description = "Action Code", example = "ACT_ROLE_READ")
    @NotBlank(message = TranslationKey.Authority.Label.ACTION_CODE)
    private String actionCode;

    @Schema(description = "Action Name")
    @NotBlank(message = TranslationKey.Authority.Label.ACTION_NAME)
    private String actionName;

    @Schema(description = "Action Type", example = "ACCESS")
    @NotBlank(message = TranslationKey.Authority.Label.ACTION_TYPE)
    private String actionType;

    @Schema(description = "Action Description")
    private String actionDescription;

    @Schema(description = "Is Active", example = "true")
    @NotNull(message = TranslationKey.Common.Label.IS_ACTIVE)
    private Boolean isActive;

    @Schema(description = "Sort Order")
    @NotNull(message = TranslationKey.Common.Label.SORT_ORDER)
    @Min(value = 1, message = TranslationKey.Common.Label.SORT_ORDER)
    private Integer sortOrder;
}
