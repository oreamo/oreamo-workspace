package com.oreamo.llm;

import java.util.List;

import com.oreamo.common.cipher.SecretCipher;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.llm.model.LLMConfig;
import com.oreamo.llm.model.LLMConfigDefaultUpdate;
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
        return llmConfigRepository.selectLLMConfigs(new LLMConfigSearch());
    }

    @Transactional(readOnly = true)
    public LLMConfig getLLMConfig(LLMConfigSearch llmConfigSearch) {
        return llmConfigRepository
                .selectLLMConfig(llmConfigSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.LLM.Label.LLM_MODEL));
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

        return getLLMConfig(LLMConfigSearch.ofLLMKey(llmConfigSave.getLlmKey()));
    }

    @Transactional
    public LLMConfig updateLLMConfig(LLMConfigUpdate llmConfigUpdate) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofLLMKey(llmConfigUpdate.getLlmKey());
        LLMConfig llmConfig = getLLMConfig(llmConfigSearch);
        if (llmConfigUpdate.hasIsActive()) {
            validateIsActiveChange(llmConfig, llmConfigUpdate.getIsActive());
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
    public LLMConfig changeDefaultLLMConfig(LLMConfigDefaultUpdate llmConfigDefaultUpdate) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofLLMKey(llmConfigDefaultUpdate.getLlmKey());
        LLMConfig llmConfig = getLLMConfig(llmConfigSearch);
        if (!llmConfig.getIsActive()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DISABLED_DEFAULT_FAILURE);
        }

        llmConfigRepository.selectLLMConfigs(LLMConfigSearch.ofLLMType(llmConfig.getLlmType())).stream()
                .filter(LLMConfig::getIsDefault)
                .findFirst()
                .ifPresent(defaultLLMConfig -> llmConfigRepository.updateLLMConfig(LLMConfigUpdate.ofDefault(
                        defaultLLMConfig.getLlmKey(), false, llmConfigDefaultUpdate.getAuthor())));

        int updatedCount = llmConfigRepository.updateLLMConfig(LLMConfigUpdate.ofDefault(
                llmConfigDefaultUpdate.getLlmKey(), true, llmConfigDefaultUpdate.getAuthor()));
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        return getLLMConfig(llmConfigSearch);
    }

    public void testLLMConfig(String llmKey) {
        LLMConfig llmConfig = getLLMConfig(LLMConfigSearch.ofLLMKey(llmKey));
        if (!llmConfig.getIsActive()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_ARCHIVED_FAILURE);
        }
        llmConfigClient.postLLMConfigTest(llmConfig.getLlmKey()).unwrap();
    }

    @Transactional
    public void deleteLLMConfig(String llmKey) {
        LLMConfigSearch llmConfigSearch = LLMConfigSearch.ofLLMKey(llmKey);
        LLMConfig llmConfig = getLLMConfig(llmConfigSearch);

        if (llmConfig.getIsDefault()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DEFAULT_DELETE_FAILURE);
        }

        int deletedCount = llmConfigRepository.deleteLLMConfig(llmConfigSearch);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    private void validateUpdatable(LLMConfig llmConfig) {
        if (!llmConfig.getIsActive()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_ARCHIVED_FAILURE);
        }
    }

    private void validateIsActiveChange(LLMConfig llmConfig, boolean isActive) {
        if (!isActive && !llmConfig.canArchive()) {
            throw new RestException(TranslationKey.LLM.Message.LLM_DEFAULT_ARCHIVE_FAILURE);
        }
    }

    private void validateLLMKeyUnique(String llmKey) {
        boolean isDuplicated = llmConfigRepository
                .selectLLMConfig(LLMConfigSearch.ofLLMKey(llmKey))
                .isPresent();
        if (isDuplicated) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE, TranslationKey.LLM.Label.LLM_KEY, llmKey);
        }
    }
}
