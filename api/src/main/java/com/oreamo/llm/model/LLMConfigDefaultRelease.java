package com.oreamo.llm.model;

import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class LLMConfigDefaultRelease extends OperationAuthor {

    @Schema(description = "LLM Key")
    private String llmKey;

    public static LLMConfigDefaultRelease ofLLMConfig(LLMConfig llmConfig, String author) {
        return LLMConfigDefaultRelease.builder()
                .llmKey(llmConfig.getLlmKey())
                .author(author)
                .build();
    }
}
