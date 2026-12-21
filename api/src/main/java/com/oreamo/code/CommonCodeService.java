package com.oreamo.code;

import java.util.List;
import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.code.model.CommonCode;
import com.oreamo.code.model.CommonCodeDelete;
import com.oreamo.code.model.CommonCodeOperation;
import com.oreamo.code.model.CommonCodeSave;
import com.oreamo.code.model.CommonCodeSearch;
import com.oreamo.code.model.CommonCodeUpdate;
import com.oreamo.code.model.CommonCodesSearch;
import com.oreamo.code.model.GroupCode;
import com.oreamo.code.model.GroupCodeSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class CommonCodeService {

    private final CommonCodeRepository commonCodeRepository;

    private final GroupCodeRepository groupCodeRepository;

    @Transactional(readOnly = true)
    public Page<CommonCode> getCommonCodes(CommonCodesSearch commonCodesSearch) {
        commonCodesSearch.validatePageable();
        return commonCodeRepository.selectCommonCodes(commonCodesSearch);
    }

    @Transactional(readOnly = true)
    public CommonCode getCommonCode(CommonCodeSearch commonCodeSearch) {
        Optional<CommonCode> foundCommonCode = commonCodeRepository.selectCommonCode(commonCodeSearch);

        return foundCommonCode.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Code.Label.COMMON_CODE));
    }

    @Transactional
    public CommonCode saveCommonCode(CommonCodeSave commonCodeSave) {
        CommonCodeSearch commonCodeSearch =
                CommonCodeSearch.ofCode(commonCodeSave.getGroupCode(), commonCodeSave.getCommonCode());
        Optional<CommonCode> existingCommonCode = commonCodeRepository.selectCommonCode(commonCodeSearch);
        if (existingCommonCode.isPresent()) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Code.Label.COMMON_CODE,
                    commonCodeSave.getCommonCode());
        }

        validateGroupCodeEnabled(commonCodeSave.getGroupCode());

        int createdCount = commonCodeRepository.insertCommonCode(commonCodeSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        Optional<CommonCode> foundCommonCode = commonCodeRepository.selectCommonCode(commonCodeSearch);

        return foundCommonCode.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public CommonCode updateCommonCode(CommonCodeUpdate commonCodeUpdate) {
        CommonCodeSearch commonCodeSearch =
                CommonCodeSearch.ofCode(commonCodeUpdate.getGroupCode(), commonCodeUpdate.getCommonCode());
        CommonCode commonCode = getCommonCode(commonCodeSearch);
        if (commonCode.isRestoring(commonCodeUpdate.getIsEnabled())) {
            validateGroupCodeEnabled(commonCode.getGroupCode());
        }

        int updatedCount = commonCodeRepository.updateCommonCode(commonCodeUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }

        Optional<CommonCode> foundCommonCode = commonCodeRepository.selectCommonCode(commonCodeSearch);

        return foundCommonCode.orElseThrow(() -> new RestException(TranslationKey.Common.Message.UPDATE_FAILURE));
    }

    @Transactional
    public void deleteCommonCode(CommonCodeDelete commonCodeDelete) {
        CommonCode commonCode = getCommonCode(
                CommonCodeSearch.ofCode(commonCodeDelete.getGroupCode(), commonCodeDelete.getCommonCode()));
        commonCode.delete();

        CommonCodeUpdate commonCodeUpdate = CommonCodeUpdate.ofDelete(commonCodeDelete);
        int deletedCount = commonCodeRepository.updateCommonCode(commonCodeUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    @Transactional
    public void operateCommonCodes(CommonCodeOperation commonCodeOperation) {
        if (commonCodeOperation.hasDeleteTargets()) {
            commonCodeOperation.getCommonCodeDeletes().forEach(this::deleteCommonCode);
        }

        if (commonCodeOperation.hasUpdateTargets()) {
            commonCodeOperation.getCommonCodeUpdates().forEach(this::updateCommonCode);
        }

        if (commonCodeOperation.hasSaveTargets()) {
            commonCodeOperation.getCommonCodeSaves().forEach(this::saveCommonCode);
        }
    }

    @Transactional
    public void deleteCommonCodesOfGroupCode(String groupCode, String author) {
        CommonCodesSearch commonCodesSearch = CommonCodesSearch.ofGroupCode(groupCode);
        List<CommonCode> commonCodes = commonCodeRepository.selectCommonCodes(commonCodesSearch);
        List<CommonCode> enabledCommonCodes =
                commonCodes.stream().filter(CommonCode::isEnabled).toList();
        enabledCommonCodes.forEach(commonCode -> {
            commonCode.delete();

            CommonCodeDelete commonCodeDelete = CommonCodeDelete.builder()
                    .groupCode(commonCode.getGroupCode())
                    .commonCode(commonCode.getCommonCode())
                    .author(author)
                    .build();
            CommonCodeUpdate commonCodeUpdate = CommonCodeUpdate.ofDelete(commonCodeDelete);
            int deletedCount = commonCodeRepository.updateCommonCode(commonCodeUpdate);
            if (deletedCount == 0) {
                throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
            }
        });
    }

    private void validateGroupCodeEnabled(String groupCode) {
        GroupCodeSearch groupCodeSearch = GroupCodeSearch.ofGroupCode(groupCode);
        GroupCode foundGroupCode = groupCodeRepository
                .selectGroupCode(groupCodeSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Code.Label.GROUP_CODE));

        if (!foundGroupCode.isEnabled()) {
            throw new RestException(TranslationKey.Code.Message.COMMON_CODE_USE_FAILURE_BY_DELETED_GROUP_CODE);
        }
    }
}
