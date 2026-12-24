package com.oreamo.user.model;

import java.util.Collection;
import java.util.List;

import com.oreamo.authority.model.RoleAction;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SessionUser implements UserDetails {

    private String username;

    private String password;

    private String roleCode;

    private List<String> actionCodes;

    private boolean passwordChangeRequired;

    private boolean enabled;

    public static SessionUser ofUser(User user, List<String> actionCodes) {
        return SessionUser.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roleCode(user.getRoleCode())
                .actionCodes(actionCodes)
                .passwordChangeRequired(user.isPasswordChangeRequired())
                .enabled(user.isEnabled())
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of((GrantedAuthority) () -> roleCode);
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public SessionUserInfo toPublicInfo(User user, List<RoleAction> roleActions, UserProfileImage userProfileImage) {
        return SessionUserInfo.builder()
                .username(username)
                .name(user.getName())
                .email(user.getEmail())
                .roleCode(roleCode)
                .roleActions(roleActions)
                .profileImageFileGroupId(userProfileImage.getFileGroupId())
                .profileImageFileId(userProfileImage.getFileId())
                .build();
    }
}
