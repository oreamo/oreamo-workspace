package com.oreamo.code.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GroupCodeUpdate extends OperationAuthor {

    @Schema(description = "Group Code", example = "USAGE")
    @NotBlank(message = TranslationKey.Code.Label.GROUP_CODE)
    private String groupCode;

    @Schema(description = "Group Code Name", example = "Usage")
    @NotBlank(message = TranslationKey.Code.Label.GROUP_CODE_NAME)
    @Size(min = 1, max = 100, message = TranslationKey.Code.Label.GROUP_CODE_NAME)
    private String groupCodeName;

    @Schema(description = "Group Code Description")
    private String groupCodeDescription;

    @Schema(description = "Is Active", example = "true")
    @NotNull(message = TranslationKey.Common.Label.IS_ACTIVE)
    private Boolean isActive;

    public boolean hasIsActiveChanged(GroupCode groupCode) {
        return !isActive.equals(groupCode.getIsActive());
    }
}
