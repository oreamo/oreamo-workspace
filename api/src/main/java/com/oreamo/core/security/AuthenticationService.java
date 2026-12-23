package com.oreamo.core.security;

import java.util.List;
import java.util.Optional;

import com.oreamo.authority.ActionExternalService;
import com.oreamo.authority.model.ActionsSearch;
import com.oreamo.authority.model.RoleAction;
import com.oreamo.user.UserExternalService;
import com.oreamo.user.model.SessionUser;
import com.oreamo.user.model.User;
import com.oreamo.user.model.UserSearch;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService implements UserDetailsService {

    private final UserExternalService userExternalService;

    private final ActionExternalService actionExternalService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserSearch userSearch = UserSearch.ofUsername(username);
        Optional<User> foundUser = userExternalService.findUser(userSearch);

        if (foundUser.isPresent()) {
            User user = foundUser.get();
            ActionsSearch actionsSearch = ActionsSearch.ofEnabledRoleCode(user.getRoleCode());
            List<RoleAction> roleActions = actionExternalService.getRoleActions(actionsSearch);
            List<String> actionCodes =
                    roleActions.stream().map(RoleAction::getActionCode).toList();
            return SessionUser.ofUser(user, actionCodes);
        }

        log.error("Username {} not found", username);
        throw new UsernameNotFoundException("Username " + username + " not found");
    }
}
