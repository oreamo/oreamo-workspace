package com.oreamo.llm;

import java.util.List;
import java.util.Optional;

import com.oreamo.common.cipher.SecretCipher;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.llm.model.LLMConfig;
import com.oreamo.llm.model.LLMConfigDefaultAssign;
import com.oreamo.llm.model.LLMConfigDefaultRelease;
import com.oreamo.llm.model.LLMConfigDelete;
import com.oreamo.llm.model.LLMConfigSave;
import com.oreamo.llm.model.LLMConfigSearch;
import com.oreamo.llm.model.LLMConfigUpdate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LLMConfigService {

    private final LLMConfigRepository llmConfigRepository;

    private final LLMConfigClient llmConfigClient;

    private final SecretCipher secretCipher;

    @Transactional(readOnly = true)
    public List<LLMConfig> getLLMConfigs() {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofEnabled();
        return llmConfigRepository.selectLLMConfigs(llmConfigSearch);
    }

    @Transactional(readOnly = true)
    public LLMConfig getLLMConfig(LLMConfigSearch llmConfigSearch) {
        Optional<LLMConfig> foundLLMConfig = llmConfigRepository.selectLLMConfig(llmConfigSearch);

        return foundLLMConfig.orElseThrow(() ->
                new RestException(TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.LLM.Label.LLM_MODEL));
    }

    @Transactional
    public LLMConfig saveLLMConfig(LLMConfigSave llmConfigSave) {
        validateLLMKeyUnique(llmConfigSave.getLlmKey());
        llmConfigSave.setLlmModel(llmConfigSave.getLlmModel().strip());
        llmConfigSave.setLlmApiKey(
                secretCipher.encrypt(llmConfigSave.getLlmApiKey().strip()));

        int createdCount = llmConfigRepository.insertLLMConfig(llmConfigSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofEnabledLLMKey(llmConfigSave.getLlmKey());

        return getLLMConfig(llmConfigSearch);
    }

    @Transactional
    public LLMConfig updateLLMConfig(LLMConfigUpdate llmConfigUpdate) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofEnabledLLMKey(llmConfigUpdate.getLlmKey());
        LLMConfig llmConfig = getLLMConfig(llmConfigSearch);
        if (llmConfigUpdate.hasArchivedChange()) {
            validateArchivedChange(llmConfig, llmConfigUpdate.getIsArchived());
        } else {
            validateUpdatable(llmConfig);
            llmConfigUpdate.setLlmModel(llmConfigUpdate.getLlmModel().strip());
            llmConfigUpdate.setLlmApiKey(
                    StringUtils.hasText(llmConfigUpdate.getLlmApiKey())
                            ? secretCipher.encrypt(
                                    llmConfigUpdate.getLlmApiKey().strip())
                            : null);
        }

        int updatedCount = llmConfigRepository.updateLLMConfig(llmConfigUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        return getLLMConfig(llmConfigSearch);
    }

    @Transactional
    public LLMConfig changeDefaultLLMConfig(LLMConfigDefaultAssign llmConfigDefaultAssign) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofEnabledLLMKey(llmConfigDefaultAssign.getLlmKey());
        LLMConfig llmConfig = getLLMConfig(llmConfigSearch);
        if (llmConfig.isArchived()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DISABLED_DEFAULT_FAILURE);
        }

        LLMConfigSearch sameTypeSearch = LLMConfigSearch.ofEnabledLLMType(llmConfig.getLlmType());
        List<LLMConfig> sameTypeLLMConfigs = llmConfigRepository.selectLLMConfigs(sameTypeSearch);
        Optional<LLMConfig> currentDefault =
                sameTypeLLMConfigs.stream().filter(LLMConfig::getIsDefault).findFirst();
        currentDefault.ifPresent(defaultLLMConfig -> {
            LLMConfigDefaultRelease llmConfigDefaultRelease =
                    LLMConfigDefaultRelease.ofLLMConfig(defaultLLMConfig, llmConfigDefaultAssign.getAuthor());
            LLMConfigUpdate releaseDefault = LLMConfigUpdate.ofDefaultRelease(llmConfigDefaultRelease);
            llmConfigRepository.updateLLMConfig(releaseDefault);
        });

        LLMConfigUpdate assignDefault = LLMConfigUpdate.ofDefaultAssign(llmConfigDefaultAssign);
        int updatedCount = llmConfigRepository.updateLLMConfig(assignDefault);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        return getLLMConfig(llmConfigSearch);
    }

    public void testLLMConfig(String llmKey) {
        LLMConfigSearch lLMConfigSearch = LLMConfigSearch.ofEnabledLLMKey(llmKey);
        LLMConfig llmConfig = getLLMConfig(lLMConfigSearch);
        if (llmConfig.isArchived()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_ARCHIVED_FAILURE);
        }
        llmConfigClient.postLLMConfigTest(llmConfig.getLlmKey()).unwrap();
    }

    @Transactional
    public void deleteLLMConfig(LLMConfigDelete llmConfigDelete) {
        LLMConfigSearch lLMConfigSearch = LLMConfigSearch.ofEnabledLLMKey(llmConfigDelete.getLlmKey());
        LLMConfig llmConfig = getLLMConfig(lLMConfigSearch);

        if (llmConfig.getIsDefault()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DEFAULT_DELETE_FAILURE);
        }

        llmConfig.delete();

        LLMConfigUpdate lLMConfigUpdate = LLMConfigUpdate.ofDelete(llmConfigDelete);
        int deletedCount = llmConfigRepository.updateLLMConfig(lLMConfigUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    private void validateUpdatable(LLMConfig llmConfig) {
        if (llmConfig.isArchived()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_ARCHIVED_FAILURE);
        }
    }

    private void validateArchivedChange(LLMConfig llmConfig, boolean isArchived) {
        if (isArchived && !llmConfig.canArchive()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DEFAULT_ARCHIVE_FAILURE);
        }
    }

    private void validateLLMKeyUnique(String llmKey) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofLLMKey(llmKey);
        Optional<LLMConfig> foundLLMConfig = llmConfigRepository.selectLLMConfig(llmConfigSearch);
        if (foundLLMConfig.isEmpty()) {
            return;
        }

        LLMConfig existingLLMConfig = foundLLMConfig.get();
        if (!existingLLMConfig.isEnabled()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_KEY_FAILURE_BY_DELETED_LLM);
        }

        throw new RestException(
                TranslationKey.Common.Message.DUPLICATE_FAILURE, TranslationKey.LLM.Label.LLM_KEY, llmKey);
    }
}
