package com.oreamo.authority;

import java.util.List;
import java.util.Optional;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleDelete;
import com.oreamo.authority.model.RoleOperation;
import com.oreamo.authority.model.RoleSave;
import com.oreamo.authority.model.RoleSearch;
import com.oreamo.authority.model.RoleUpdate;
import com.oreamo.authority.model.RolesSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;
import com.oreamo.user.UserExternalService;
import com.oreamo.user.model.User;
import com.oreamo.user.model.UsersSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    private final UserExternalService userExternalService;

    @Transactional(readOnly = true)
    public Page<Role> getRoles(RolesSearch rolesSearch) {
        rolesSearch.validatePageable();
        return roleRepository.selectRoles(rolesSearch);
    }

    @Transactional(readOnly = true)
    public Role getRole(RoleSearch roleSearch) {
        Optional<Role> foundRole = roleRepository.selectRole(roleSearch);

        return foundRole.orElseThrow(() -> new RestException(
                TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ROLE));
    }

    @Transactional
    public Role saveRole(RoleSave roleSave) {
        RoleSearch roleSearch = RoleSearch.ofRoleCode(roleSave.getRoleCode());
        Optional<Role> existingRole = roleRepository.selectRole(roleSearch);
        if (existingRole.isPresent()) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Authority.Label.ROLE_CODE,
                    roleSave.getRoleCode());
        }

        int createdCount = roleRepository.insertRole(roleSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        Optional<Role> foundRole = roleRepository.selectRole(roleSearch);

        return foundRole.orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public void updateRole(RoleUpdate roleUpdate) {
        RoleSearch roleSearch = RoleSearch.ofRoleCode(roleUpdate.getRoleCode());
        Role role = getRole(roleSearch);
        if (role.isDeleting(roleUpdate.getIsEnabled())) {
            validateDeletable(role.getRoleCode());
        }

        int updatedCount = roleRepository.updateRole(roleUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }
    }

    @Transactional
    public void deleteRole(RoleDelete roleDelete) {
        RoleSearch roleSearch = RoleSearch.ofRoleCode(roleDelete.getRoleCode());
        Role role = getRole(roleSearch);
        role.delete();
        validateDeletable(role.getRoleCode());

        RoleUpdate roleUpdate = RoleUpdate.ofDelete(roleDelete);
        int deletedCount = roleRepository.updateRole(roleUpdate);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    @Transactional
    public void operateRoles(RoleOperation roleOperation) {
        if (roleOperation.hasDeleteTargets()) {
            roleOperation.getRoleDeletes().forEach(this::deleteRole);
        }

        if (roleOperation.hasUpdateTargets()) {
            roleOperation.getRoleUpdates().forEach(this::updateRole);
        }

        if (roleOperation.hasSaveTargets()) {
            roleOperation.getRoleSaves().forEach(this::saveRole);
        }
    }

    private void validateDeletable(String roleCode) {
        UsersSearch usersSearch = UsersSearch.ofEnabledRoleCode(roleCode);
        List<User> enabledUsers = userExternalService.getUsers(usersSearch);
        if (!enabledUsers.isEmpty()) {
            throw new RestException(TranslationKey.Authority.Message.ROLE_DELETE_FAILURE_BY_USERS);
        }
    }
}
