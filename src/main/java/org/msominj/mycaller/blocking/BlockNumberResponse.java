package org.msominj.mycaller.blocking;

import java.time.Instant;

public record BlockNumberResponse(String userId, String phoneNumber, boolean blocked, Instant blockedAt) {
}
