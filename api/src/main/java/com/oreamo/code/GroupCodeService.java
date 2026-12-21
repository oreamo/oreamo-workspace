package com.oreamo.code;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.github.pagehelper.Page;
import com.oreamo.code.model.CommonCode;
import com.oreamo.code.model.CommonCodesSearch;
import com.oreamo.code.model.GroupCode;
import com.oreamo.code.model.GroupCodeArchive;
import com.oreamo.code.model.GroupCodeDelete;
import com.oreamo.code.model.GroupCodeOperation;
import com.oreamo.code.model.GroupCodeRestore;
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
        return groupCodeRepository
                .selectGroupCode(groupCodeSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Code.Label.GROUP_CODE));
    }

    @Transactional
    public GroupCode saveGroupCode(GroupCodeSave groupCodeSave) {
        if (groupCodeRepository.existsGroupCode(groupCodeSave.getGroupCode())) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Code.Label.GROUP_CODE,
                    groupCodeSave.getGroupCode());
        }

        int createdCount = groupCodeRepository.insertGroupCode(groupCodeSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeSave.getGroupCode());
        Optional<GroupCode> foundGroupCode = groupCodeRepository.selectGroupCode(groupCodeSearch);

        return foundGroupCode.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public GroupCode updateGroupCode(GroupCodeUpdate groupCodeUpdate) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeUpdate.getGroupCode());
        groupCodeRepository
                .selectGroupCode(groupCodeSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Code.Label.GROUP_CODE));

        int updatedCount = groupCodeRepository.updateGroupCode(groupCodeUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        return groupCodeRepository
                .selectGroupCode(groupCodeSearch)
                .orElseThrow(() -> new RestException(TranslationKey.Common.Message.UPDATE_FAILURE));
    }

    @Transactional
    public void archiveGroupCode(GroupCodeArchive groupCodeArchive) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeArchive.getGroupCode());
        getGroupCode(groupCodeSearch);

        int archivedCount = groupCodeRepository.archiveGroupCode(groupCodeArchive);
        if (archivedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.ARCHIVE_FAILURE);
        }

        groupCodeRepository.archiveCommonCodesByGroupCodeArchive(groupCodeArchive);
    }

    @Transactional
    public void restoreGroupCode(GroupCodeRestore groupCodeRestore) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeRestore.getGroupCode());
        getGroupCode(groupCodeSearch);

        int restoredCount = groupCodeRepository.restoreGroupCode(groupCodeRestore);
        if (restoredCount == 0) {
            throw new RestException(TranslationKey.Common.Message.RESTORE_FAILURE);
        }
    }

    @Transactional
    public void deleteGroupCode(GroupCodeDelete groupCodeDelete) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCodeDelete.getGroupCode());
        getGroupCode(groupCodeSearch);

        int deletedCount = groupCodeRepository.deleteGroupCode(groupCodeDelete);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }

        groupCodeRepository.deleteCommonCodesByGroupCodeDelete(groupCodeDelete);
    }

    @Transactional
    public void operateGroupCodes(GroupCodeOperation groupCodeOperation) {
        if (groupCodeOperation.hasArchiveTargets()) {
            groupCodeOperation.getGroupCodeArchives().forEach(this::archiveGroupCode);
        }

        if (groupCodeOperation.hasUpdateTargets()) {
            groupCodeOperation.getGroupCodeUpdates().forEach(this::updateGroupCode);
        }

        if (groupCodeOperation.hasSaveTargets()) {
            groupCodeOperation.getGroupCodeSaves().forEach(this::saveGroupCode);
        }
    }
}
