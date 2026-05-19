package org.msominj.mycaller.caller;

import org.msominj.mycaller.blocking.BlocklistService;
import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.msominj.mycaller.reporting.SpamReputation;
import org.msominj.mycaller.reporting.SpamReputationService;
import org.springframework.stereotype.Service;

@Service
public class CallerLookupService {

    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final CallerDirectoryService callerDirectoryService;
    private final SpamReputationService spamReputationService;
    private final BlocklistService blocklistService;

    public CallerLookupService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            CallerDirectoryService callerDirectoryService,
            SpamReputationService spamReputationService,
            BlocklistService blocklistService) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.callerDirectoryService = callerDirectoryService;
        this.spamReputationService = spamReputationService;
        this.blocklistService = blocklistService;
    }

    public CallerLookupResponse lookup(String userId, String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        CallerIdentity identity = callerDirectoryService.findByPhoneNumber(normalizedPhoneNumber)
                .orElse(new CallerIdentity(normalizedPhoneNumber, "Unknown Caller", null, null, false));
        SpamReputation reputation = spamReputationService.reputationFor(normalizedPhoneNumber);
        boolean blocked = blocklistService.isBlocked(userId, normalizedPhoneNumber);

        return new CallerLookupResponse(
                normalizedPhoneNumber,
                identity.callerName(),
                identity.businessName(),
                identity.businessCategory(),
                identity.verifiedBusiness(),
                reputation.spamScore(),
                reputation.riskLevel(),
                blocked,
                recommendation(reputation.spamScore(), blocked));
    }

    private String recommendation(int spamScore, boolean blocked) {
        if (blocked) {
            return "REJECT_CALL";
        }
        if (spamScore >= 75) {
            return "WARN_AND_SUGGEST_BLOCK";
        }
        if (spamScore >= 40) {
            return "WARN";
        }
        return "ALLOW";
    }
}
