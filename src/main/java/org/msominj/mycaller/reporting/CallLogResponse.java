package org.msominj.mycaller.reporting;

import java.time.Instant;

public record CallLogResponse(Long id, String phoneNumber, String callerName, Instant timestamp, String direction, String source, String userPhone) {
    public CallLogResponse(CallLogEntity e) {
        this(e.getId(), e.getPhoneNumber(), e.getCallerName(), e.getTimestamp(), e.getDirection(), e.getSource(), e.getUserPhone());
    }
}
