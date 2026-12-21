package com.oreamo.file.model;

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
public class FileDelete extends OperationAuthor {

    @Schema(description = "File Group ID", hidden = true)
    private String fileGroupId;

    @Schema(description = "File ID", hidden = true)
    private String fileId;
}
