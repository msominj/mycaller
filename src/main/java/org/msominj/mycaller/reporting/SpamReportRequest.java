package org.msominj.mycaller.reporting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SpamReportRequest(
        @NotBlank String phoneNumber,
        @NotNull SpamCategory category,
        String notes) {
}
