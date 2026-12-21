package com.oreamo.user.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserUpdate extends OperationAuthor {

    @Schema(description = "Username")
    @NotBlank(message = TranslationKey.User.Label.USERNAME)
    private String username;

    @Schema(description = "Name", example = "Admin")
    @NotBlank(message = TranslationKey.User.Label.NAME)
    @Size(max = 100, message = TranslationKey.User.Label.NAME)
    private String name;

    @Schema(description = "Email", example = "user@example.com")
    @NotBlank(message = TranslationKey.User.Label.EMAIL)
    @Email(message = TranslationKey.User.Label.EMAIL)
    @Size(max = 100, message = TranslationKey.User.Label.EMAIL)
    private String email;

    @Schema(description = "Role Code", example = "ROLE_PROJECT_DEVELOPER")
    @NotBlank(message = TranslationKey.Authority.Label.ROLE)
    private String roleCode;

    @Schema(description = "Whether the data is enabled")
    @NotNull(message = TranslationKey.Common.Label.IS_ENABLED)
    private Boolean isEnabled;

    public static UserUpdate ofIsEnabled(String username, Boolean isEnabled, String author) {
        UserUpdate userUpdate = new UserUpdate();
        userUpdate.setUsername(username);
        userUpdate.setIsEnabled(isEnabled);
        userUpdate.setAuthor(author);
        return userUpdate;
    }
}
