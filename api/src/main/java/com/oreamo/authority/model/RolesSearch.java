package com.oreamo.authority.model;

import java.util.List;

import com.oreamo.common.enums.DataStatus;
import com.oreamo.common.model.Pagination;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class RolesSearch extends Pagination {

    @Schema(description = "Role Name")
    private String roleName;

    @Schema(description = "Action Codes")
    private List<String> actionCodes;

    @Schema(description = "Data Status", example = "ENABLED")
    private String dataStatus;

    public static RolesSearch ofEnabled() {
        return RolesSearch.builder().dataStatus(DataStatus.ENABLED.getValue()).build();
    }
}
