package org.msominj.mycaller.caller;

public record CallerLookupResponse(
        String phoneNumber,
        String callerName,
        String businessName,
        String businessCategory,
        boolean verifiedBusiness,
        int spamScore,
        String riskLevel,
        boolean blocked,
        String recommendation) {
}
