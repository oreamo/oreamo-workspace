package com.oreamo.common.model;

import java.time.LocalDateTime;

import com.oreamo.common.enums.DataStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DataRecord {

    @Schema(description = "Data Status")
    private String dataStatus = DataStatus.ENABLED.getValue();

    @Schema(description = "Creator", example = "oreamo-system")
    private String createdBy = "oreamo-system";

    @Schema(description = "Created Date Time", example = "2024-01-01T12:00:00")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "Updator", example = "oreamo-system")
    private String updatedBy = "oreamo-system";

    @Schema(description = "Updated Date Time", example = "2024-01-02T12:00:00")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public boolean isEnabled() {
        return DataStatus.ofValue(dataStatus).isEnabled();
    }

    public boolean isArchived() {
        return DataStatus.ofValue(dataStatus).isArchived();
    }
}
