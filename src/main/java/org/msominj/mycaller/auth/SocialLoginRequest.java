package org.msominj.mycaller.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SocialLoginRequest(
        @NotBlank @Pattern(regexp = "GOOGLE|FACEBOOK") String provider,
        @NotBlank @Email String email,
        @NotBlank String name,
        String avatar,
        String providerUserId) {
}
