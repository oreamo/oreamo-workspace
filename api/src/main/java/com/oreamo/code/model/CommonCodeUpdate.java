package com.oreamo.code.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
public class CommonCodeUpdate extends OperationAuthor {

    @Schema(description = "Group Code")
    @NotBlank(message = TranslationKey.Code.Label.GROUP_CODE)
    private String groupCode;

    @Schema(description = "Common Code")
    @NotBlank(message = TranslationKey.Code.Label.COMMON_CODE)
    private String commonCode;

    @Schema(description = "Common Code Name")
    @NotBlank(message = TranslationKey.Code.Label.COMMON_CODE_NAME)
    @Size(min = 1, max = 100, message = TranslationKey.Code.Label.COMMON_CODE_NAME)
    private String commonCodeName;

    @Schema(description = "Common Code Description")
    private String commonCodeDescription;

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    @JsonIgnore
    private boolean enabledOnly;

    public static CommonCodeUpdate ofIsEnabled(String groupCode, String commonCode, Boolean isEnabled, String author) {
        CommonCodeUpdate commonCodeUpdate = CommonCodeUpdate.builder()
                .groupCode(groupCode)
                .commonCode(commonCode)
                .isEnabled(isEnabled)
                .enabledOnly(true)
                .build();
        commonCodeUpdate.setAuthor(author);
        return commonCodeUpdate;
    }
}
