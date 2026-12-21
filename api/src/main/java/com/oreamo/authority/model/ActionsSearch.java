package com.oreamo.authority.model;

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
public class ActionsSearch extends Pagination {

    @Schema(description = "Role Code", example = "ROLE_SERVICE_ADMIN")
    private String roleCode;

    @Schema(description = "Data Status", example = "ENABLED")
    private String dataStatus;

    public static ActionsSearch ofEnabled() {
        return ActionsSearch.builder().dataStatus(DataStatus.ENABLED.getValue()).build();
    }

    public static ActionsSearch ofEnabledRoleCode(String roleCode) {
        return ActionsSearch.builder()
                .roleCode(roleCode)
                .dataStatus(DataStatus.ENABLED.getValue())
                .build();
    }
}
