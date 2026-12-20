package com.oreamo.authority.model;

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

    @Schema(description = "Is Active", example = "true")
    private Boolean isActive;

    public static ActionsSearch ofActive() {
        return ActionsSearch.builder().isActive(true).build();
    }

    public static ActionsSearch ofActiveRoleCode(String roleCode) {
        return ActionsSearch.builder().roleCode(roleCode).isActive(true).build();
    }
}
