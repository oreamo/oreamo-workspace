package com.oreamo.user;

import jakarta.validation.Valid;

import com.github.pagehelper.Page;
import com.oreamo.authority.model.ActionCode;
import com.oreamo.common.dto.PageResponse;
import com.oreamo.common.dto.RestResponse;
import com.oreamo.core.security.Authorize;
import com.oreamo.user.model.User;
import com.oreamo.user.model.UserArchive;
import com.oreamo.user.model.UserDelete;
import com.oreamo.user.model.UserOperation;
import com.oreamo.user.model.UserPasswordReset;
import com.oreamo.user.model.UserRestore;
import com.oreamo.user.model.UserSave;
import com.oreamo.user.model.UserSearch;
import com.oreamo.user.model.UserUpdate;
import com.oreamo.user.model.UsersSearch;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "User", description = "User API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get Users")
    @GetMapping
    @Authorize(actions = ActionCode.ACT_USER_READ)
    public RestResponse<PageResponse<User>> getUsers(@Valid @ModelAttribute UsersSearch usersSearch) {
        Page<User> users = userService.getUsers(usersSearch);
        return RestResponse.ofSuccess(PageResponse.ofPage(users));
    }

    @Operation(summary = "Get User")
    @GetMapping("/{username}")
    @Authorize(actions = ActionCode.ACT_USER_READ)
    public RestResponse<User> getUser(@ModelAttribute UserSearch userSearch) {
        User foundUser = userService.getUser(userSearch);
        return RestResponse.ofSuccess(foundUser);
    }

    @Operation(summary = "Post User")
    @PostMapping
    @Authorize(actions = ActionCode.ACT_USER_CREATE)
    public RestResponse<User> postUser(@Valid @RequestBody UserSave userSave) {
        User createdUser = userService.saveUser(userSave);
        return RestResponse.ofSuccess(createdUser);
    }

    @Operation(summary = "Reset User Password")
    @PostMapping("/password/reset")
    @Authorize(actions = ActionCode.ACT_USER_PASSWORD_RESET)
    public RestResponse<Boolean> resetUserPassword(@Valid @RequestBody UserPasswordReset userPasswordReset) {
        userService.resetUserPassword(userPasswordReset);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put User")
    @PutMapping("/{username}")
    @Authorize(actions = ActionCode.ACT_USER_UPDATE)
    public RestResponse<Void> putUser(@Valid @RequestBody UserUpdate userUpdate) {
        userService.updateUser(userUpdate);
        return RestResponse.ofSuccess(null);
    }

    @Operation(summary = "Put User Archive")
    @PutMapping("/{username}/archive")
    @Authorize(actions = ActionCode.ACT_USER_ARCHIVE)
    public RestResponse<Boolean> putUserArchive(@Valid @RequestBody UserArchive userArchive) {
        userService.archiveUser(userArchive);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Put User Restore")
    @PutMapping("/{username}/restore")
    @Authorize(actions = ActionCode.ACT_USER_RESTORE)
    public RestResponse<Boolean> putUserRestore(@Valid @RequestBody UserRestore userRestore) {
        userService.restoreUser(userRestore);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Delete User")
    @DeleteMapping("/{username}")
    @Authorize(actions = ActionCode.ACT_USER_DELETE)
    public RestResponse<Boolean> deleteUser(@Valid @RequestBody UserDelete userDelete) {
        userService.deleteUser(userDelete);
        return RestResponse.ofSuccess(true);
    }

    @Operation(summary = "Operate Users")
    @PostMapping("/operation")
    @Authorize(actions = {ActionCode.ACT_USER_CREATE, ActionCode.ACT_USER_UPDATE, ActionCode.ACT_USER_ARCHIVE})
    public RestResponse<Boolean> operateUsers(@Valid @RequestBody UserOperation userOperation) {
        userService.operateUsers(userOperation);
        return RestResponse.ofSuccess(true);
    }
}
