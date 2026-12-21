package com.oreamo.authority;

import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleArchive;
import com.oreamo.authority.model.RoleDelete;
import com.oreamo.authority.model.RoleRestore;
import com.oreamo.authority.model.RoleSave;
import com.oreamo.authority.model.RoleSearch;
import com.oreamo.authority.model.RoleUpdate;
import com.oreamo.authority.model.RolesSearch;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleRepository {

    Page<Role> selectRoles(RolesSearch rolesSearch);

    Optional<Role> selectRole(RoleSearch roleSearch);

    boolean existsRole(String roleCode);

    int insertRole(RoleSave roleSave);

    int updateRole(RoleUpdate roleUpdate);

    int archiveRole(RoleArchive roleArchive);

    int restoreRole(RoleRestore roleRestore);

    int deleteRole(RoleDelete roleDelete);
}
