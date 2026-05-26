package org.msominj.mycaller.caller;

public record CallerScreenResponse(
        CallerLookupResponse caller,
        String action,
        boolean autoBlocked,
        String policyReason) {
}
