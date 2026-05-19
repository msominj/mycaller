package org.msominj.mycaller.caller;

public record CallerIdentity(
        String phoneNumber,
        String callerName,
        String businessName,
        String businessCategory,
        boolean verifiedBusiness) {
}
