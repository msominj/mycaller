package org.msominj.mycaller.blocking;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record BulkBlockNumberRequest(
        @NotEmpty List<String> phoneNumbers,
        String reason) {
}
