package org.msominj.mycaller.caller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CallerScreenRequest(
        @NotBlank String phoneNumber,
        @Min(0) @Max(100) Integer autoBlockThreshold,
        boolean autoBlock) {
}
