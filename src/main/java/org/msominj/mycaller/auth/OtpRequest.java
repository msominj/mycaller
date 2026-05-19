package org.msominj.mycaller.auth;

import jakarta.validation.constraints.NotBlank;

public record OtpRequest(@NotBlank String phoneNumber) {
}
