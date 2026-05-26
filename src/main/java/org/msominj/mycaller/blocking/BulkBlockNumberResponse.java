package org.msominj.mycaller.blocking;

import java.util.List;

public record BulkBlockNumberResponse(
        String userId,
        int requested,
        int blocked,
        List<BlockNumberResponse> numbers) {
}
