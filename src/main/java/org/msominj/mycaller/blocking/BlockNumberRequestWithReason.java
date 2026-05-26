package org.msominj.mycaller.blocking;

import jakarta.validation.constraints.NotBlank;

public record BlockNumberRequestWithReason(@NotBlank String phoneNumber, String reason) implements BlockNumberRequest {
    @Override
    public String reason() { return reason; }
}