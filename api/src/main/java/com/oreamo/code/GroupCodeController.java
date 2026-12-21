package com.oreamo.code;

import jakarta.validation.Valid;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.ActionCode;
import com.oreamo.code.model.GroupCode;
import com.oreamo.code.model.GroupCodeArchive;
import com.oreamo.code.model.GroupCodeDelete;
import com.oreamo.code.model.GroupCodeOperation;
import com.oreamo.code.model.GroupCodeRestore;
import com.oreamo.code.model.GroupCodeSave;
import com.oreamo.code.model.GroupCodeSearch;
import com.oreamo.code.model.GroupCodeUpdate;
import com.oreamo.code.model.GroupCodesSearch;
import com.oreamo.common.dto.PageResponse;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Group Code", description = "Group Code API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/group-codes")
public class GroupCodeController {

    private final GroupCodeService groupCodeService;

    @Operation(summary = "Get Group Codes")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_READ)
    public RestResponse<PageResponse<GroupCode>> getGroupCodes(
            @Valid @ModelAttribute GroupCodesSearch groupCodesSearch) {
        Page<GroupCode> groupCodes = groupCodeService.getGroupCodes(groupCodesSearch);
        return RestResponse.ofSuccess(PageResponse.ofPage(groupCodes));
    }

    @Operation(summary = "Get Group Code")
    @GetMapping("/{groupCode}")
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_READ)
    public RestResponse<GroupCode> getGroupCode(@ModelAttribute GroupCodeSearch groupCodeSearch) {
        GroupCode foundGroupCode = groupCodeService.getGroupCode(groupCodeSearch);
        return RestResponse.ofSuccess(foundGroupCode);
    }

    @Operation(summary = "Post Group Code")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_CREATE)
    public RestResponse<GroupCode> postGroupCode(@Valid @RequestBody GroupCodeSave groupCodeSave) {
        GroupCode createdGroupCode = groupCodeService.saveGroupCode(groupCodeSave);
        return RestResponse.ofSuccess(createdGroupCode);
    }

    @Operation(summary = "Put Group Code")
    @PutMapping("/{groupCode}")
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_UPDATE)
    public RestResponse<GroupCode> putGroupCode(@Valid @RequestBody GroupCodeUpdate groupCodeUpdate) {
        GroupCode updatedGroupCode = groupCodeService.updateGroupCode(groupCodeUpdate);
        return RestResponse.ofSuccess(updatedGroupCode);
    }

    @Operation(summary = "Put Group Code Archive")
    @PutMapping("/{groupCode}/archive")
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_ARCHIVE)
    public RestResponse<Boolean> putGroupCodeArchive(@Valid @RequestBody GroupCodeArchive groupCodeArchive) {
        groupCodeService.archiveGroupCode(groupCodeArchive);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put Group Code Restore")
    @PutMapping("/{groupCode}/restore")
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_RESTORE)
    public RestResponse<Boolean> putGroupCodeRestore(@Valid @RequestBody GroupCodeRestore groupCodeRestore) {
        groupCodeService.restoreGroupCode(groupCodeRestore);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete Group Code")
    @DeleteMapping("/{groupCode}")
    @Authorize(actions = ActionCode.ACT_GROUP_CODE_DELETE)
    public RestResponse<Boolean> deleteGroupCode(@Valid @RequestBody GroupCodeDelete groupCodeDelete) {
        groupCodeService.deleteGroupCode(groupCodeDelete);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Operate Group Codes")
    @PostMapping("/operation")
    @Authorize(
            actions = {
                ActionCode.ACT_GROUP_CODE_CREATE,
                ActionCode.ACT_GROUP_CODE_UPDATE,
                ActionCode.ACT_GROUP_CODE_ARCHIVE
            })
    public RestResponse<Boolean> operateGroupCodes(@Valid @RequestBody GroupCodeOperation groupCodeOperation) {
        groupCodeService.operateGroupCodes(groupCodeOperation);
        return RestResponse.ofSuccess(true);
    }
}
