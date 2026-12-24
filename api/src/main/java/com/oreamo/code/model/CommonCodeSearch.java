package com.oreamo.code.model;

import jakarta.validation.constraints.NotBlank;

import com.oreamo.common.constant.TranslationKey;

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
public class CommonCodeSearch {

    @Schema(description = "Group Code")
    @NotBlank(message = TranslationKey.Code.Label.GROUP_CODE)
    private String groupCode;

    @Schema(description = "Common Code")
    private String commonCode;

    @Schema(description = "Whether the data is enabled")
    private Boolean isEnabled;

    public static CommonCodeSearch ofCode(String groupCode, String commonCode) {
        return CommonCodeSearch.builder()
                .groupCode(groupCode)
                .commonCode(commonCode)
                .build();
    }
}
