package com.oreamo.code.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    public static GroupCodeUpdate ofDelete(GroupCodeDelete groupCodeDelete) {
        return GroupCodeUpdate.builder()
                .groupCode(groupCodeDelete.getGroupCode())
                .isEnabled(false)
                .author(groupCodeDelete.getAuthor())
                .build();
    }
}
