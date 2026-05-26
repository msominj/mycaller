package org.msominj.mycaller.blocking;

import java.time.Instant;

public record BlockUnblockAuditDTO(
    String userId,
    String phoneNumber,
    boolean blocked,
    Instant eventAt,
    String reason
) {}
