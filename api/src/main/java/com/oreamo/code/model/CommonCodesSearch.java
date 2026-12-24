package com.oreamo.code.model;

import java.util.List;

import com.oreamo.common.model.Pagination;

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
public class CommonCodesSearch extends Pagination {

    @Schema(description = "Group Code")
    private String groupCode;

    @Schema(description = "Group Codes")
    private List<String> groupCodes;

    @Schema(description = "Common Code")
    private String commonCode;

    @Schema(description = "Whether the data is enabled", example = "true")
    private Boolean isEnabled;

    public static CommonCodesSearch ofGroupCode(String groupCode) {
        return CommonCodesSearch.builder().groupCode(groupCode).build();
    }

    public static CommonCodesSearch ofEnabledGroupCodes(List<String> groupCodes) {
        return CommonCodesSearch.builder()
                .groupCodes(groupCodes)
                .isEnabled(true)
                .build();
    }
}
