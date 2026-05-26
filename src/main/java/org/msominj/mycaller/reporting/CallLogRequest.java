package org.msominj.mycaller.reporting;

import jakarta.validation.constraints.NotBlank;

public record CallLogRequest(
        @NotBlank String phoneNumber,
        String callerName,
        String direction,
        String source,
        String timestamp
) {
}
