package com.oreamo.code;

import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.code.model.CommonCode;
import com.oreamo.code.model.CommonCodeArchive;
import com.oreamo.code.model.CommonCodeDelete;
import com.oreamo.code.model.CommonCodeRestore;
import com.oreamo.code.model.CommonCodeSave;
import com.oreamo.code.model.CommonCodeSearch;
import com.oreamo.code.model.CommonCodeUpdate;
import com.oreamo.code.model.CommonCodesSearch;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommonCodeRepository {

    Page<CommonCode> selectCommonCodes(CommonCodesSearch commonCodesSearch);

    Optional<CommonCode> selectCommonCode(CommonCodeSearch commonCodeSearch);

    boolean existsCommonCode(CommonCodeSearch commonCodeSearch);

    int insertCommonCode(CommonCodeSave commonCodeSave);

    int updateCommonCode(CommonCodeUpdate commonCodeUpdate);

    int archiveCommonCode(CommonCodeArchive commonCodeArchive);

    int restoreCommonCode(CommonCodeRestore commonCodeRestore);

    int deleteCommonCode(CommonCodeDelete commonCodeDelete);
}
