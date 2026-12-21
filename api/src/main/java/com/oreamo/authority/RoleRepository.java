package com.oreamo.authority;

import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Role;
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
}
