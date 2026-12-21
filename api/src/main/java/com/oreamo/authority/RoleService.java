package com.oreamo.authority;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleArchive;
import com.oreamo.authority.model.RoleDelete;
import com.oreamo.authority.model.RoleOperation;
import com.oreamo.authority.model.RoleRestore;
import com.oreamo.authority.model.RoleSave;
import com.oreamo.authority.model.RoleSearch;
import com.oreamo.authority.model.RoleUpdate;
import com.oreamo.authority.model.RolesSearch;
import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.exception.RestException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public Page<Role> getRoles(RolesSearch rolesSearch) {
        rolesSearch.validatePageable();
        return roleRepository.selectRoles(rolesSearch);
    }

    @Transactional(readOnly = true)
    public Role getRole(RoleSearch roleSearch) {
        return roleRepository
                .selectRole(roleSearch)
                .orElseThrow(() -> new RestException(
                        TranslationKey.Common.Message.NOT_FOUND_FAILURE, TranslationKey.Authority.Label.ROLE));
    }

    @Transactional
    public Role saveRole(RoleSave roleSave) {
        RoleSearch roleSearch = RoleSearch.ofRoleCode(roleSave.getRoleCode());
        if (roleRepository.existsRole(roleSave.getRoleCode())) {
            throw new RestException(
                    TranslationKey.Common.Message.DUPLICATE_FAILURE,
                    TranslationKey.Authority.Label.ROLE_CODE,
                    roleSave.getRoleCode());
        }

        int createdCount = roleRepository.insertRole(roleSave);
        if (createdCount == 0) {
            throw new RestException(TranslationKey.Common.Message.CREATE_FAILURE);
        }

        return roleRepository
                .selectRole(roleSearch)
                .orElseThrow(() -> new RestException(TranslationKey.Common.Message.CREATE_FAILURE));
    }

    @Transactional
    public void updateRole(RoleUpdate roleUpdate) {
        RoleSearch roleSearch = RoleSearch.ofRoleCode(roleUpdate.getRoleCode());
        getRole(roleSearch);

        int updatedCount = roleRepository.updateRole(roleUpdate);
        if (updatedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.UPDATE_FAILURE);
        }
    }

    @Transactional
    public void archiveRole(RoleArchive roleArchive) {
        getRole(RoleSearch.ofRoleCode(roleArchive.getRoleCode()));

        int archivedCount = roleRepository.archiveRole(roleArchive);
        if (archivedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.ARCHIVE_FAILURE);
        }
    }

    @Transactional
    public void restoreRole(RoleRestore roleRestore) {
        getRole(RoleSearch.ofRoleCode(roleRestore.getRoleCode()));

        int restoredCount = roleRepository.restoreRole(roleRestore);
        if (restoredCount == 0) {
            throw new RestException(TranslationKey.Common.Message.RESTORE_FAILURE);
        }
    }

    @Transactional
    public void deleteRole(RoleDelete roleDelete) {
        getRole(RoleSearch.ofRoleCode(roleDelete.getRoleCode()));

        int deletedCount = roleRepository.deleteRole(roleDelete);
        if (deletedCount == 0) {
            throw new RestException(TranslationKey.Common.Message.DELETE_FAILURE);
        }
    }

    @Transactional
    public void operateRoles(RoleOperation roleOperation) {
        if (roleOperation.hasArchiveTargets()) {
            roleOperation.getRoleArchives().forEach(this::archiveRole);
        }

        if (roleOperation.hasUpdateTargets()) {
            roleOperation.getRoleUpdates().forEach(this::updateRole);
        }

        if (roleOperation.hasSaveTargets()) {
            roleOperation.getRoleSaves().forEach(this::saveRole);
        }
    }
}
