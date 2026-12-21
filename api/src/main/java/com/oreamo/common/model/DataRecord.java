package com.oreamo.common.model;

import java.time.LocalDateTime;

import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DataRecord {

    @Schema(description = "Whether the data is enabled")
    private Boolean isEnabled = true;

    @Schema(description = "Creator", example = "oreamo-system")
    private String createdBy = "oreamo-system";

    @Schema(description = "Created Date Time", example = "2024-01-01T12:00:00")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Schema(description = "Updator", example = "oreamo-system")
    private String updatedBy = "oreamo-system";

    @Schema(description = "Updated Date Time", example = "2024-01-02T12:00:00")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public boolean isEnabled() {
        return Boolean.TRUE.equals(isEnabled);
    }

    public boolean isDeleting(Boolean nextIsEnabled) {
        return isEnabled() && Boolean.FALSE.equals(nextIsEnabled);
    }

    public boolean isRestoring(Boolean nextIsEnabled) {
        return !isEnabled() && Boolean.TRUE.equals(nextIsEnabled);
    }

    public void delete() {
        if (!isEnabled()) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
        isEnabled = false;
    }
}
