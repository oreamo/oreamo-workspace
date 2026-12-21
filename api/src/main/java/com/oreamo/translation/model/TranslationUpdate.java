package com.oreamo.translation.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TranslationUpdate extends OperationAuthor {

    @Schema(description = "Translation Group")
    @NotBlank(message = TranslationKey.Translation.Label.TRANSLATION_GROUP)
    private String translationGroup;

    @Schema(description = "Translation Type")
    @NotBlank(message = TranslationKey.Translation.Label.TRANSLATION_TYPE)
    private String translationType;

    @Schema(description = "Translation Code")
    @NotBlank(message = TranslationKey.Translation.Label.TRANSLATION_CODE)
    private String translationCode;

    @Schema(description = "Translation Locale")
    @NotBlank(message = TranslationKey.Translation.Label.TRANSLATION_LOCALE)
    private String translationLocale;

    @Schema(description = "Translation Content")
    @NotBlank(message = TranslationKey.Translation.Label.TRANSLATION_CONTENT)
    private String translationContent;

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    @JsonIgnore
    private boolean enabledOnly;

    public static TranslationUpdate ofIsEnabled(
            String translationGroup,
            String translationType,
            String translationCode,
            String translationLocale,
            Boolean isEnabled,
            String author) {
        TranslationUpdate translationUpdate = new TranslationUpdate();
        translationUpdate.setTranslationGroup(translationGroup);
        translationUpdate.setTranslationType(translationType);
        translationUpdate.setTranslationCode(translationCode);
        translationUpdate.setTranslationLocale(translationLocale);
        translationUpdate.setIsEnabled(isEnabled);
        translationUpdate.setEnabledOnly(true);
        translationUpdate.setAuthor(author);
        return translationUpdate;
    }
}
