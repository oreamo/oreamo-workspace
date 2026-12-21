package com.oreamo.code.model;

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

    @Schema(description = "Whether the data is used")
    @NotNull(message = TranslationKey.Common.Label.IS_USED)
    private Boolean isUsed;

    @JsonIgnore
    private boolean usedOnly;

    public static CommonCodeUpdate ofIsUsed(String groupCode, String commonCode, Boolean isUsed, String author) {
        CommonCodeUpdate commonCodeUpdate = new CommonCodeUpdate();
        commonCodeUpdate.setGroupCode(groupCode);
        commonCodeUpdate.setCommonCode(commonCode);
        commonCodeUpdate.setIsUsed(isUsed);
        commonCodeUpdate.setUsedOnly(true);
        commonCodeUpdate.setAuthor(author);
        return commonCodeUpdate;
    }
}
