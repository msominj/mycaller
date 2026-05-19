package org.msominj.mycaller.blocking;

import jakarta.validation.constraints.NotBlank;

public record BlockNumberRequest(@NotBlank String phoneNumber) {
}
