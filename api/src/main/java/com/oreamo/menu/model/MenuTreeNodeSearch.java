package com.oreamo.menu.model;

import java.util.List;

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
public class MenuTreeNodeSearch {

    @Schema(description = "Accessible Action Codes", hidden = true)
    private List<String> accessibleActionCodes;

    public static MenuTreeNodeSearch ofAccessibleActionCodes(List<String> accessibleActionCodes) {
        return MenuTreeNodeSearch.builder()
                .accessibleActionCodes(accessibleActionCodes)
                .build();
    }

    public boolean hasAccessibleActions() {
        return accessibleActionCodes != null && !accessibleActionCodes.isEmpty();
    }
}
