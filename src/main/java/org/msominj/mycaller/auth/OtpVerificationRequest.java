package org.msominj.mycaller.auth;

import jakarta.validation.constraints.NotBlank;

public record OtpVerificationRequest(
        @NotBlank String phoneNumber,
        @NotBlank String otp,
        @NotBlank String deviceId) {
}
