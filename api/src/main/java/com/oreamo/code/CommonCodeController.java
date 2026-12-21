package com.oreamo.code;

import java.util.List;

import jakarta.validation.Valid;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.ActionCode;
import com.oreamo.code.model.*;
import com.oreamo.common.dto.PageResponse;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Common Code", description = "Common Code API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/common-codes")
public class CommonCodeController {

    private final CommonCodeService commonCodeService;

    @Operation(summary = "Get Common Codes")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_READ)
    public RestResponse<PageResponse<CommonCode>> getCommonCodes(@ModelAttribute CommonCodesSearch commonCodesSearch) {
        Page<CommonCode> commonCodes = commonCodeService.getCommonCodes(commonCodesSearch);
        return RestResponse.ofSuccess(PageResponse.ofPage(commonCodes));
    }

    @Operation(summary = "Get Common Code Infos")
    @GetMapping("/infos")
    public RestResponse<List<CommonCodeInfo>> getCommonCodeInfos(@RequestParam List<String> groupCodes) {
        CommonCodesSearch commonCodesSearch = CommonCodesSearch.ofEnabledGroupCodes(groupCodes);
        Page<CommonCode> commonCodes = commonCodeService.getCommonCodes(commonCodesSearch);
        List<CommonCodeInfo> commonCodeInfos =
                commonCodes.stream().map(CommonCode::toCommonCodeInfo).toList();
        return RestResponse.ofSuccess(commonCodeInfos);
    }

    @Operation(summary = "Get Common Code")
    @GetMapping("/{commonCode}")
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_READ)
    public RestResponse<CommonCode> getCommonCode(@Valid @ModelAttribute CommonCodeSearch commonCodeSearch) {
        CommonCode foundCommonCode = commonCodeService.getCommonCode(commonCodeSearch);
        return RestResponse.ofSuccess(foundCommonCode);
    }

    @Operation(summary = "Post Common Code")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_CREATE)
    public RestResponse<CommonCode> postCommonCode(@Valid @RequestBody CommonCodeSave commonCodeSave) {
        CommonCode createdCommonCode = commonCodeService.saveCommonCode(commonCodeSave);
        return RestResponse.ofSuccess(createdCommonCode);
    }

    @Operation(summary = "Put Common Code")
    @PutMapping("/{commonCode}")
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_UPDATE)
    public RestResponse<CommonCode> putCommonCode(@Valid @RequestBody CommonCodeUpdate commonCodeUpdate) {
        CommonCode updatedCommonCode = commonCodeService.updateCommonCode(commonCodeUpdate);
        return RestResponse.ofSuccess(updatedCommonCode);
    }

    @Operation(summary = "Put Common Code Archive")
    @PutMapping("/{commonCode}/archive")
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_ARCHIVE)
    public RestResponse<Boolean> putCommonCodeArchive(@Valid @RequestBody CommonCodeArchive commonCodeArchive) {
        commonCodeService.archiveCommonCode(commonCodeArchive);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put Common Code Restore")
    @PutMapping("/{commonCode}/restore")
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_RESTORE)
    public RestResponse<Boolean> putCommonCodeRestore(@Valid @RequestBody CommonCodeRestore commonCodeRestore) {
        commonCodeService.restoreCommonCode(commonCodeRestore);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete Common Code")
    @DeleteMapping("/{commonCode}")
    @Authorize(actions = ActionCode.ACT_COMMON_CODE_DELETE)
    public RestResponse<Boolean> deleteCommonCode(@Valid @RequestBody CommonCodeDelete commonCodeDelete) {
        commonCodeService.deleteCommonCode(commonCodeDelete);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Operate Common Codes")
    @PostMapping("/operation")
    @Authorize(
            actions = {
                ActionCode.ACT_COMMON_CODE_CREATE,
                ActionCode.ACT_COMMON_CODE_UPDATE,
                ActionCode.ACT_COMMON_CODE_ARCHIVE
            })
    public RestResponse<Boolean> operateCommonCodes(@Valid @RequestBody CommonCodeOperation commonCodeOperation) {
        commonCodeService.operateCommonCodes(commonCodeOperation);
        return RestResponse.ofSuccess(true);
    }
}
