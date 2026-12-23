package com.oreamo.llm.model;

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
public class LLMConfigSearch {

    @Schema(description = "LLM Key")
    private String llmKey;

    @Schema(description = "LLM Type")
    private String llmType;

    @Schema(description = "Whether the data is enabled", example = "true")
    private Boolean isEnabled;

    public static LLMConfigSearch ofEnabled() {
        return LLMConfigSearch.builder().isEnabled(true).build();
    }

    public static LLMConfigSearch ofLLMKey(String llmKey) {
        return LLMConfigSearch.builder().llmKey(llmKey).build();
    }

    public static LLMConfigSearch ofEnabledLLMKey(String llmKey) {
        return LLMConfigSearch.builder().llmKey(llmKey).isEnabled(true).build();
    }

    public static LLMConfigSearch ofEnabledLLMType(String llmType) {
        return LLMConfigSearch.builder().llmType(llmType).isEnabled(true).build();
    }
}
