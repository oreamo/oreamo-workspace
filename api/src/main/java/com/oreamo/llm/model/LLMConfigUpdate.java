package com.oreamo.llm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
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
public class LLMConfigUpdate extends OperationAuthor {

    @Schema(description = "LLM Key")
    @NotBlank(message = TranslationKey.LLM.Label.LLM_KEY)
    private String llmKey;

    @Schema(description = "LLM Provider")
    @NotBlank(message = TranslationKey.LLM.Label.LLM_PROVIDER)
    @Pattern(regexp = "NVIDIA", message = TranslationKey.LLM.Label.LLM_PROVIDER)
    private String llmProvider;

    @Schema(description = "LLM Model")
    @NotBlank(message = TranslationKey.LLM.Label.LLM_MODEL)
    @Size(max = 200, message = TranslationKey.LLM.Label.LLM_MODEL)
    private String llmModel;

    @Schema(description = "LLM API Key, empty to keep the registered one")
    @Size(max = 200, message = TranslationKey.LLM.Label.LLM_API_KEY)
    private String llmApiKey;

    @JsonIgnore
    private Boolean isArchived;

    @JsonIgnore
    private Boolean isEnabled;

    @JsonIgnore
    private Boolean isDefault;

    public boolean hasArchivedChange() {
        return isArchived != null;
    }

    public static LLMConfigUpdate ofDefaultAssign(LLMConfigDefaultAssign llmConfigDefaultAssign) {
        return LLMConfigUpdate.builder()
                .llmKey(llmConfigDefaultAssign.getLlmKey())
                .isDefault(true)
                .author(llmConfigDefaultAssign.getAuthor())
                .build();
    }

    public static LLMConfigUpdate ofDefaultRelease(LLMConfigDefaultRelease llmConfigDefaultRelease) {
        return LLMConfigUpdate.builder()
                .llmKey(llmConfigDefaultRelease.getLlmKey())
                .isDefault(false)
                .author(llmConfigDefaultRelease.getAuthor())
                .build();
    }

    public static LLMConfigUpdate ofArchive(LLMConfigArchive llmConfigArchive) {
        return LLMConfigUpdate.builder()
                .llmKey(llmConfigArchive.getLlmKey())
                .isArchived(true)
                .author(llmConfigArchive.getAuthor())
                .build();
    }

    public static LLMConfigUpdate ofDelete(LLMConfigDelete llmConfigDelete) {
        return LLMConfigUpdate.builder()
                .llmKey(llmConfigDelete.getLlmKey())
                .isEnabled(false)
                .author(llmConfigDelete.getAuthor())
                .build();
    }

    public static LLMConfigUpdate ofRestore(LLMConfigRestore llmConfigRestore) {
        return LLMConfigUpdate.builder()
                .llmKey(llmConfigRestore.getLlmKey())
                .isArchived(false)
                .author(llmConfigRestore.getAuthor())
                .build();
    }
}
