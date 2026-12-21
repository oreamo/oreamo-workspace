package com.oreamo.llm;

import java.util.List;
import java.util.Optional;

import com.oreamo.llm.model.LLMConfig;
import com.oreamo.llm.model.LLMConfigSave;
import com.oreamo.llm.model.LLMConfigSearch;
import com.oreamo.llm.model.LLMConfigUpdate;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LLMConfigRepository {

    List<LLMConfig> selectLLMConfigs(LLMConfigSearch llmConfigSearch);

    Optional<LLMConfig> selectLLMConfig(LLMConfigSearch llmConfigSearch);

    boolean existsLLMConfig(String llmKey);

    int insertLLMConfig(LLMConfigSave llmConfigSave);

    int updateLLMConfig(LLMConfigUpdate llmConfigUpdate);

    int deleteLLMConfig(LLMConfigSearch llmConfigSearch);
}
