package com.oreamo.translation;

import java.util.List;

import com.github.pagehelper.Page;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.translation.model.Translation;
import com.oreamo.translation.model.TranslationDelete;
import com.oreamo.translation.model.TranslationInfo;
import com.oreamo.translation.model.TranslationOperation;
import com.oreamo.translation.model.TranslationSave;
import com.oreamo.translation.model.TranslationSearch;
import com.oreamo.translation.model.TranslationUpdate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TranslationService {

    private final TranslationRepository translationRepository;

    @Transactional(readOnly = true)
    public Page<Translation> getTranslations(TranslationSearch translationSearch) {
        translationSearch.validatePageable();
        return translationRepository.selectTranslations(translationSearch);
    }

    @Transactional(readOnly = true)
    public List<TranslationInfo> getTranslationInfos() {
        TranslationSearch translationSearch = TranslationSearch.ofEnabled();
        List<Translation> translations = translationRepository.selectTranslations(translationSearch);
        return translations.stream().map(Translation::toTranslationInfo).toList();
    }

    @Transactional(readOnly = true)
    public Translation getTranslationOrThrow(TranslationSearch translationSearch) {
        return translationRepository
                .selectTranslation(translationSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE,
                        TranslationKey.Translation.Label.TRANSLATION_CODE));
    }

    @Transactional
    public Translation saveTranslation(TranslationSave translationSave) {
        TranslationSearch translationSearch = TranslationSearch.ofKey(
                translationSave.getTranslationGroup(),
                translationSave.getTranslationType(),
                translationSave.getTranslationCode(),
                translationSave.getTranslationLocale());
        if (translationRepository.existsTranslation(translationSearch)) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Translation.Label.TRANSLATION_CODE,
                    translationSave.getTranslationCode());
        }

        int createdCount = translationRepository.insertTranslation(translationSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        return translationRepository
                .selectTranslation(translationSearch)
                .orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public Translation updateTranslation(TranslationUpdate translationUpdate) {
        TranslationSearch translationSearch = TranslationSearch.ofKey(
                translationUpdate.getTranslationGroup(),
                translationUpdate.getTranslationType(),
                translationUpdate.getTranslationCode(),
                translationUpdate.getTranslationLocale());
        Translation translation = getTranslationOrThrow(translationSearch);

        int updatedCount = translationRepository.updateTranslation(translationUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        return translationRepository
                .selectTranslation(translationSearch)
                .orElseThrow(() -> new RestException(TranslationKey.Common.Message.UPDATE_FAILURE));
    }

    @Transactional
    public void deleteTranslation(TranslationDelete translationDelete) {
        Translation translation = getTranslationOrThrow(TranslationSearch.ofKey(
                translationDelete.getTranslationGroup(),
                translationDelete.getTranslationType(),
                translationDelete.getTranslationCode(),
                translationDelete.getTranslationLocale()));
        translation.delete();

        int deletedCount = translationRepository.updateTranslation(TranslationUpdate.ofIsEnabled(
                translation.getTranslationGroup(),
                translation.getTranslationType(),
                translation.getTranslationCode(),
                translation.getTranslationLocale(),
                translation.getIsEnabled(),
                translationDelete.getAuthor()));
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    @Transactional
    public void operateTranslations(TranslationOperation translationOperation) {
        if (translationOperation.hasDeleteTargets()) {
            translationOperation.getTranslationDeletes().forEach(this::deleteTranslation);
        }

        if (translationOperation.hasUpdateTargets()) {
            translationOperation.getTranslationUpdates().forEach(this::updateTranslation);
        }

        if (translationOperation.hasSaveTargets()) {
            translationOperation.getTranslationSaves().forEach(this::saveTranslation);
        }
    }
}
