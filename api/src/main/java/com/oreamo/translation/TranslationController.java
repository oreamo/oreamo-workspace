package com.oreamo.translation;

import java.util.List;

import jakarta.validation.Valid;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.ActionCode;
import com.oreamo.common.dto.PageResponse;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;
import com.oreamo.translation.model.Translation;
import com.oreamo.translation.model.TranslationArchive;
import com.oreamo.translation.model.TranslationDelete;
import com.oreamo.translation.model.TranslationInfo;
import com.oreamo.translation.model.TranslationOperation;
import com.oreamo.translation.model.TranslationRestore;
import com.oreamo.translation.model.TranslationSave;
import com.oreamo.translation.model.TranslationSearch;
import com.oreamo.translation.model.TranslationUpdate;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Translation", description = "Translation API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/translations")
public class TranslationController {

    private final TranslationService translationService;

    @Operation(summary = "Get Translations")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_TRANSLATION_READ)
    public RestResponse<PageResponse<Translation>> getTranslations(
            @ModelAttribute TranslationSearch translationSearch) {
        Page<Translation> translations = translationService.getTranslations(translationSearch);
        return RestResponse.ofSuccess(PageResponse.ofPage(translations));
    }

    @Operation(summary = "Get Translation Information")
    @GetMapping("/infos")
    public RestResponse<List<TranslationInfo>> getTranslationInfos() {
        List<TranslationInfo> translationInfos = translationService.getTranslationInfos();
        return RestResponse.ofSuccess(translationInfos);
    }

    @Operation(summary = "Post Translation")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_TRANSLATION_CREATE)
    public RestResponse<Translation> postTranslation(@Valid @RequestBody TranslationSave translationSave) {
        Translation createdTranslation = translationService.saveTranslation(translationSave);
        return RestResponse.ofSuccess(createdTranslation);
    }

    @Operation(summary = "Put Translation")
    @PutMapping("/{translationCode}")
    @Authorize(actions = ActionCode.ACT_TRANSLATION_UPDATE)
    public RestResponse<Translation> putTranslation(@Valid @RequestBody TranslationUpdate translationUpdate) {
        Translation updatedTranslation = translationService.updateTranslation(translationUpdate);
        return RestResponse.ofSuccess(updatedTranslation);
    }

    @Operation(summary = "Put Translation Archive")
    @PutMapping("/{translationCode}/archive")
    @Authorize(actions = ActionCode.ACT_TRANSLATION_ARCHIVE)
    public RestResponse<Boolean> putTranslationArchive(@Valid @RequestBody TranslationArchive translationArchive) {
        translationService.archiveTranslation(translationArchive);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put Translation Restore")
    @PutMapping("/{translationCode}/restore")
    @Authorize(actions = ActionCode.ACT_TRANSLATION_RESTORE)
    public RestResponse<Boolean> putTranslationRestore(@Valid @RequestBody TranslationRestore translationRestore) {
        translationService.restoreTranslation(translationRestore);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete Translation")
    @DeleteMapping("/{translationCode}")
    @Authorize(actions = ActionCode.ACT_TRANSLATION_DELETE)
    public RestResponse<Boolean> deleteTranslation(@Valid @RequestBody TranslationDelete translationDelete) {
        translationService.deleteTranslation(translationDelete);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Operate Translations")
    @PostMapping("/operation")
    @Authorize(
            actions = {
                ActionCode.ACT_TRANSLATION_CREATE,
                ActionCode.ACT_TRANSLATION_UPDATE,
                ActionCode.ACT_TRANSLATION_ARCHIVE
            })
    public RestResponse<Boolean> operateTranslations(@Valid @RequestBody TranslationOperation translationOperation) {
        translationService.operateTranslations(translationOperation);
        return RestResponse.ofSuccess(true);
    }
}
