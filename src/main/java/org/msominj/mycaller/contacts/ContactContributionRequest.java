package org.msominj.mycaller.contacts;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record ContactContributionRequest(
        @NotEmpty
        @Size(max = 1000)
        List<@Valid ContactContributionItem> contacts) {
}
