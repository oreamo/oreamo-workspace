package com.oreamo.llm.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.common.model.DataRecord;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LLMConfig extends DataRecord {

    @Schema(description = "LLM Key")
    private String llmKey;

    @Schema(description = "LLM Type")
    private String llmType;

    @Schema(description = "LLM Provider")
    private String llmProvider;

    @Schema(description = "LLM Model")
    private String llmModel;

    @Schema(description = "Whether the model is the default of its type")
    private Boolean isDefault;

    @Schema(description = "Whether the model is archived")
    private Boolean isArchived;

    @JsonIgnore
    public boolean isArchived() {
        return Boolean.TRUE.equals(isArchived);
    }

    @Override
    public void delete() {
        if (!isArchived()) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
        super.delete();
    }

    public boolean canArchive() {
        return !isDefault;
    }
}
