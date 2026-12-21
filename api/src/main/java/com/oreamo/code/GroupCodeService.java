package com.oreamo.code;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.github.pagehelper.Page;
import com.oreamo.code.model.CommonCode;
import com.oreamo.code.model.CommonCodesSearch;
import com.oreamo.code.model.GroupCode;
import com.oreamo.code.model.GroupCodeDelete;
import com.oreamo.code.model.GroupCodeOperation;
import com.oreamo.code.model.GroupCodeSave;
import com.oreamo.code.model.GroupCodeSearch;
import com.oreamo.code.model.GroupCodeUpdate;
import com.oreamo.code.model.GroupCodesSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupCodeService {

    private final GroupCodeRepository groupCodeRepository;

    private final CommonCodeService commonCodeService;

    @Transactional(readOnly = true)
    public Page<GroupCode> getGroupCodes(GroupCodesSearch groupCodesSearch) {
        groupCodesSearch.validatePageable();
        Page<GroupCode> groupCodes = groupCodeRepository.selectGroupCodes(groupCodesSearch);

        boolean hasGroupCodes = !CollectionUtils.isEmpty(groupCodes);
        if (hasGroupCodes && groupCodesSearch.isIncludeCommonCodes()) {
            List<String> groupCodeValues =
                    groupCodes.stream().map(GroupCode::getGroupCode).toList();
            List<CommonCode> commonCodes = commonCodeService.getCommonCodes(
                    CommonCodesSearch.builder().groupCodes(groupCodeValues).build());
            Map<String, List<CommonCode>> groupCodeCommonCodes =
                    commonCodes.stream().collect(Collectors.groupingBy(CommonCode::getGroupCode));
            groupCodes.forEach(groupCode ->
                    groupCode.setCommonCodes(groupCodeCommonCodes.getOrDefault(groupCode.getGroupCode(), List.of())));
        }

        return groupCodes;
    }

    @Transactional(readOnly = true)
    public GroupCode getGroupCode(GroupCodeSearch groupCodeSearch) {
        Optional<GroupCode> foundGroupCode = groupCodeRepository.selectGroupCode(groupCodeSearch);

        return foundGroupCode.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Code.Label.GROUP_CODE));
    }

    @Transactional
    public GroupCode saveGroupCode(GroupCodeSave groupCodeSave) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeSave.getGroupCode());
        Optional<GroupCode> existingGroupCode = groupCodeRepository.selectGroupCode(groupCodeSearch);
        if (existingGroupCode.isPresent()) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Code.Label.GROUP_CODE,
                    groupCodeSave.getGroupCode());
        }

        int createdCount = groupCodeRepository.insertGroupCode(groupCodeSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        Optional<GroupCode> foundGroupCode = groupCodeRepository.selectGroupCode(groupCodeSearch);

        return foundGroupCode.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public GroupCode updateGroupCode(GroupCodeUpdate groupCodeUpdate) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeUpdate.getGroupCode());
        GroupCode groupCode = getGroupCode(groupCodeSearch);

        int updatedCount = groupCodeRepository.updateGroupCode(groupCodeUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        if (groupCode.isDeleting(groupCodeUpdate.getIsEnabled())) {
            commonCodeService.deleteCommonCodesOfGroupCode(groupCode.getGroupCode(), groupCodeUpdate.getAuthor());
        }

        Optional<GroupCode> foundGroupCode = groupCodeRepository.selectGroupCode(groupCodeSearch);

        return foundGroupCode.orElseThrow(() -> new RestException(TranslationKey.Common.Message.UPDATE_FAILURE));
    }

    @Transactional
    public void deleteGroupCode(GroupCodeDelete groupCodeDelete) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeDelete.getGroupCode());
        GroupCode groupCode = getGroupCode(groupCodeSearch);
        groupCode.delete();

        GroupCodeUpdate groupCodeUpdate = GroupCodeUpdate.ofDelete(groupCodeDelete);
        int deletedCount = groupCodeRepository.updateGroupCode(groupCodeUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }

        commonCodeService.deleteCommonCodesOfGroupCode(groupCode.getGroupCode(), groupCodeDelete.getAuthor());
    }

    @Transactional
    public void operateGroupCodes(GroupCodeOperation groupCodeOperation) {
        if (groupCodeOperation.hasDeleteTargets()) {
            groupCodeOperation.getGroupCodeDeletes().forEach(this::deleteGroupCode);
        }

        if (groupCodeOperation.hasUpdateTargets()) {
            groupCodeOperation.getGroupCodeUpdates().forEach(this::updateGroupCode);
        }

        if (groupCodeOperation.hasSaveTargets()) {
            groupCodeOperation.getGroupCodeSaves().forEach(this::saveGroupCode);
        }
    }
}
