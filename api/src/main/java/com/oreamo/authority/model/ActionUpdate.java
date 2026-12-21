package com.oreamo.authority.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionUpdate extends OperationAuthor {

    @Schema(description = "Action Code", example = "ACT_ROLE_READ")
    @NotBlank(message = TranslationKey.Authority.Label.ACTION_CODE)
    private String actionCode;

    @Schema(description = "Action Name")
    @NotBlank(message = TranslationKey.Authority.Label.ACTION_NAME)
    private String actionName;

    @Schema(description = "Action Description")
    private String actionDescription;

    @Schema(description = "Sort Order")
    @NotNull(message = TranslationKey.Common.Label.SORT_ORDER)
    @Min(value = 1, message = TranslationKey.Common.Label.SORT_ORDER)
    private Integer sortOrder;

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    @JsonIgnore
    private boolean enabledOnly;

    public static ActionUpdate ofIsEnabled(String actionCode, Boolean isEnabled, String author) {
        ActionUpdate actionUpdate = ActionUpdate.builder()
                .actionCode(actionCode)
                .isEnabled(isEnabled)
                .enabledOnly(true)
                .build();
        actionUpdate.setAuthor(author);
        return actionUpdate;
    }
}
