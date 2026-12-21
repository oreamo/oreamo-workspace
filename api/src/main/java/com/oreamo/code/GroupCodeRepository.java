package com.oreamo.code;

import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.code.model.GroupCode;
import com.oreamo.code.model.GroupCodeArchive;
import com.oreamo.code.model.GroupCodeDelete;
import com.oreamo.code.model.GroupCodeRestore;
import com.oreamo.code.model.GroupCodeSave;
import com.oreamo.code.model.GroupCodeSearch;
import com.oreamo.code.model.GroupCodeUpdate;
import com.oreamo.code.model.GroupCodesSearch;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GroupCodeRepository {

    Page<GroupCode> selectGroupCodes(GroupCodesSearch groupCodesSearch);

    Optional<GroupCode> selectGroupCode(GroupCodeSearch groupCodeSearch);

    boolean existsGroupCode(String groupCode);

    int insertGroupCode(GroupCodeSave groupCodeSave);

    int updateGroupCode(GroupCodeUpdate groupCodeUpdate);

    int archiveGroupCode(GroupCodeArchive groupCodeArchive);

    int archiveCommonCodesByGroupCodeArchive(GroupCodeArchive groupCodeArchive);

    int restoreGroupCode(GroupCodeRestore groupCodeRestore);

    int deleteGroupCode(GroupCodeDelete groupCodeDelete);

    int deleteCommonCodesByGroupCodeDelete(GroupCodeDelete groupCodeDelete);
}
