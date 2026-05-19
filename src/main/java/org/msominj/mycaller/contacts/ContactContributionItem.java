package org.msominj.mycaller.contacts;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactContributionItem(
        @NotBlank
        @Pattern(regexp = "^[a-fA-F0-9]{64}$", message = "must be a SHA-256 hex hash")
        String phoneHash,

        @NotBlank
        @Size(max = 160)
        String label) {
}
