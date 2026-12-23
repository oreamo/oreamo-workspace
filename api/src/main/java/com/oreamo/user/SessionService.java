package com.oreamo.user;

import java.util.List;

import com.oreamo.authority.ActionExternalService;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;
import com.oreamo.common.cache.RedisRepository;
import com.oreamo.user.model.SessionUser;
import com.oreamo.user.model.SessionUserInfo;
import com.oreamo.user.model.User;
import com.oreamo.user.model.UserProfileImage;
import com.oreamo.user.model.UserSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class SessionService {

    private final RedisRepository redisRepository;

    private final UserService userService;

    private final ActionExternalService actionExternalService;

    @Transactional(readOnly = true)
    public SessionUserInfo getSessionUserInfo(SessionUser sessionUser) {
        ActionsSearch actionsSearch = ActionsSearch.ofEnabledRoleCode(sessionUser.getRoleCode());
        List<RoleAction> roleActions = actionExternalService.getRoleActions(actionsSearch);

        UserSearch userSearch = UserSearch.ofUsername(sessionUser.getUsername());
        User user = userService.getUser(userSearch);
        UserProfileImage userProfileImage = userService.getUserProfileImage(userSearch);

        return sessionUser.toPublicInfo(user, roleActions, userProfileImage);
    }

    @Transactional
    public void logout(String username) {
        redisRepository.delete(username);
    }
}
