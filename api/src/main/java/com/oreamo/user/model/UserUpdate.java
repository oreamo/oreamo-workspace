package com.oreamo.user.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.oreamo.common.constant.TranslationKey;
import com.oreamo.common.model.OperationAuthor;

import io.swagger.v3.oas.annotations.media.Schema;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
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
        return UserUpdate.builder()
                .username(username)
                .isEnabled(isEnabled)
                .author(author)
                .build();
    }
}
