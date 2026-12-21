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

    @JsonIgnore
    private boolean enabledOnly;

    public static GroupCodeUpdate ofIsEnabled(String groupCode, Boolean isEnabled, String author) {
        GroupCodeUpdate groupCodeUpdate = GroupCodeUpdate.builder()
                .groupCode(groupCode)
                .isEnabled(isEnabled)
                .enabledOnly(true)
                .build();
        groupCodeUpdate.setAuthor(author);
        return groupCodeUpdate;
    }
}
