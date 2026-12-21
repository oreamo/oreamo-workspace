package com.oreamo.translation.model;

import jakarta.validation.constraints.NotBlank;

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
public class TranslationArchive extends OperationAuthor {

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
}
