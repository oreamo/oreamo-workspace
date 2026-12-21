package com.oreamo.authority;

import java.util.List;

import jakarta.validation.Valid;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.ActionCode;
import com.oreamo.authority.model.Role;
import com.oreamo.authority.model.RoleArchive;
import com.oreamo.authority.model.RoleDelete;
import com.oreamo.authority.model.RoleInfo;
import com.oreamo.authority.model.RoleOperation;
import com.oreamo.authority.model.RoleRestore;
import com.oreamo.authority.model.RoleSave;
import com.oreamo.authority.model.RoleSearch;
import com.oreamo.authority.model.RoleUpdate;
import com.oreamo.authority.model.RolesSearch;
import com.oreamo.common.dto.PageResponse;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Role", description = "Role API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Get Roles")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_ROLE_READ)
    public RestResponse<PageResponse<Role>> getRoles(@ModelAttribute RolesSearch rolesSearch) {
        Page<Role> roles = roleService.getRoles(rolesSearch);
        return RestResponse.ofSuccess(PageResponse.ofPage(roles));
    }

    @Operation(summary = "Get Role Infos")
    @GetMapping("/infos")
    public RestResponse<List<RoleInfo>> getRoleInfos() {
        Page<Role> roles = roleService.getRoles(RolesSearch.ofEnabled());
        List<RoleInfo> roleInfos = roles.stream().map(Role::toRoleInfo).toList();
        return RestResponse.ofSuccess(roleInfos);
    }

    @Operation(summary = "Get Role")
    @GetMapping("/{roleCode}")
    @Authorize(actions = ActionCode.ACT_ROLE_READ)
    public RestResponse<Role> getRole(@ModelAttribute RoleSearch roleSearch) {
        Role foundRole = roleService.getRole(roleSearch);
        return RestResponse.ofSuccess(foundRole);
    }

    @Operation(summary = "Post Role")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_ROLE_CREATE)
    public RestResponse<Role> postRole(@Valid @RequestBody RoleSave roleSave) {
        Role createdRole = roleService.saveRole(roleSave);
        return RestResponse.ofSuccess(createdRole);
    }

    @Operation(summary = "Put Role")
    @PutMapping("/{roleCode}")
    @Authorize(actions = ActionCode.ACT_ROLE_UPDATE)
    public RestResponse<Void> putRole(@Valid @RequestBody RoleUpdate roleUpdate) {
        roleService.updateRole(roleUpdate);
        return RestResponse.ofSuccess(null);
    }

    @Operation(summary = "Put Role Archive")
    @PutMapping("/{roleCode}/archive")
    @Authorize(actions = ActionCode.ACT_ROLE_ARCHIVE)
    public RestResponse<Boolean> putRoleArchive(@Valid @RequestBody RoleArchive roleArchive) {
        roleService.archiveRole(roleArchive);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put Role Restore")
    @PutMapping("/{roleCode}/restore")
    @Authorize(actions = ActionCode.ACT_ROLE_RESTORE)
    public RestResponse<Boolean> putRoleRestore(@Valid @RequestBody RoleRestore roleRestore) {
        roleService.restoreRole(roleRestore);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete Role")
    @DeleteMapping("/{roleCode}")
    @Authorize(actions = ActionCode.ACT_ROLE_DELETE)
    public RestResponse<Boolean> deleteRole(@Valid @RequestBody RoleDelete roleDelete) {
        roleService.deleteRole(roleDelete);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Operate Roles")
    @PostMapping("/operation")
    @Authorize(actions = {ActionCode.ACT_ROLE_CREATE, ActionCode.ACT_ROLE_UPDATE, ActionCode.ACT_ROLE_ARCHIVE})
    public RestResponse<Boolean> operateRoles(@Valid @RequestBody RoleOperation roleOperation) {
        roleService.operateRoles(roleOperation);
        return RestResponse.ofSuccess(true);
    }
}
