package com.oreamo.llm;

import java.util.List;

import jakarta.validation.Valid;

import com.oreamo.authority.model.ActionCode;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;
import com.oreamo.llm.model.LLMConfig;
import com.oreamo.llm.model.LLMConfigArchive;
import com.oreamo.llm.model.LLMConfigDefaultAssign;
import com.oreamo.llm.model.LLMConfigDelete;
import com.oreamo.llm.model.LLMConfigRestore;
import com.oreamo.llm.model.LLMConfigSave;
import com.oreamo.llm.model.LLMConfigUpdate;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "LLM Config", description = "LLM Config API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/llm-configs")
public class LLMConfigController {

    private final LLMConfigService llmConfigService;

    @Operation(summary = "Get LLM Configs")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_READ)
    public RestResponse<List<LLMConfig>> getLLMConfigs() {
        List<LLMConfig> llmConfigs = llmConfigService.getLLMConfigs();
        return RestResponse.ofSuccess(llmConfigs);
    }

    @Operation(summary = "Post LLM Config")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_CREATE)
    public RestResponse<LLMConfig> postLLMConfig(@Valid @RequestBody LLMConfigSave llmConfigSave) {
        LLMConfig createdLLMConfig = llmConfigService.saveLLMConfig(llmConfigSave);
        return RestResponse.ofSuccess(createdLLMConfig);
    }

    @Operation(summary = "Put LLM Config")
    @PutMapping("/{llmKey}")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_UPDATE)
    public RestResponse<LLMConfig> putLLMConfig(@Valid @RequestBody LLMConfigUpdate llmConfigUpdate) {
        LLMConfig updatedLLMConfig = llmConfigService.updateLLMConfig(llmConfigUpdate);
        return RestResponse.ofSuccess(updatedLLMConfig);
    }

    @Operation(summary = "Put Default LLM Config")
    @PutMapping("/{llmKey}/default")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_SET_DEFAULT)
    public RestResponse<LLMConfig> putDefaultLLMConfig(@ModelAttribute LLMConfigDefaultAssign llmConfigDefaultAssign) {
        LLMConfig defaultLLMConfig = llmConfigService.changeDefaultLLMConfig(llmConfigDefaultAssign);
        return RestResponse.ofSuccess(defaultLLMConfig);
    }

    @Operation(summary = "Put LLM Config Archive")
    @PutMapping("/{llmKey}/archive")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_ARCHIVE)
    public RestResponse<LLMConfig> putLLMConfigArchive(@ModelAttribute LLMConfigArchive llmConfigArchive) {
        LLMConfig archivedLLMConfig = llmConfigService.updateLLMConfig(LLMConfigUpdate.ofArchive(llmConfigArchive));
        return RestResponse.ofSuccess(archivedLLMConfig);
    }

    @Operation(summary = "Put LLM Config Restore")
    @PutMapping("/{llmKey}/restore")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_RESTORE)
    public RestResponse<LLMConfig> putLLMConfigRestore(@ModelAttribute LLMConfigRestore llmConfigRestore) {
        LLMConfig restoredLLMConfig = llmConfigService.updateLLMConfig(LLMConfigUpdate.ofRestore(llmConfigRestore));
        return RestResponse.ofSuccess(restoredLLMConfig);
    }

    @Operation(summary = "Post LLM Config Test")
    @PostMapping("/{llmKey}/test")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_CONNECTION_TEST)
    public RestResponse<Boolean> postLLMConfigTest(@PathVariable String llmKey) {
        llmConfigService.testLLMConfig(llmKey);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete LLM Config")
    @DeleteMapping("/{llmKey}")
    @Authorize(actions = ActionCode.ACT_LLM_CONFIG_DELETE)
    public RestResponse<Boolean> deleteLLMConfig(@ModelAttribute LLMConfigDelete llmConfigDelete) {
        llmConfigService.deleteLLMConfig(llmConfigDelete);
        return RestResponse.ofSuccess(true);
    }
}
