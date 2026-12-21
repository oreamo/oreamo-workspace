package com.oreamo.llm.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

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

    public static LLMConfigUpdate ofDefault(String llmKey, boolean isDefault, String author) {
        LLMConfigUpdate llmConfigUpdate =
                LLMConfigUpdate.builder().llmKey(llmKey).isDefault(isDefault).build();
        llmConfigUpdate.setAuthor(author);
        return llmConfigUpdate;
    }

    public static LLMConfigUpdate ofArchive(LLMConfigArchive llmConfigArchive) {
        LLMConfigUpdate llmConfigUpdate = LLMConfigUpdate.builder()
                .llmKey(llmConfigArchive.getLlmKey())
                .isArchived(true)
                .build();
        llmConfigUpdate.setAuthor(llmConfigArchive.getAuthor());
        return llmConfigUpdate;
    }

    public static LLMConfigUpdate ofDelete(LLMConfigDelete llmConfigDelete) {
        LLMConfigUpdate llmConfigUpdate = LLMConfigUpdate.builder()
                .llmKey(llmConfigDelete.getLlmKey())
                .isEnabled(false)
                .build();
        llmConfigUpdate.setAuthor(llmConfigDelete.getAuthor());
        return llmConfigUpdate;
    }

    public static LLMConfigUpdate ofRestore(LLMConfigRestore llmConfigRestore) {
        LLMConfigUpdate llmConfigUpdate = LLMConfigUpdate.builder()
                .llmKey(llmConfigRestore.getLlmKey())
                .isArchived(false)
                .build();
        llmConfigUpdate.setAuthor(llmConfigRestore.getAuthor());
        return llmConfigUpdate;
    }
}
