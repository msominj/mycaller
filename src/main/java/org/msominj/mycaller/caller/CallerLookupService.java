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

    public CallerScreenResponse screen(String userId, CallerScreenRequest request) {
        CallerLookupResponse caller = lookup(userId, request.phoneNumber());
        int threshold = request.autoBlockThreshold() == null ? 85 : request.autoBlockThreshold();
        boolean shouldAutoBlock = request.autoBlock()
                && !caller.blocked()
                && !caller.verifiedBusiness()
                && caller.spamScore() >= threshold;

        if (shouldAutoBlock) {
            blocklistService.block(userId, new CallerScreenBlockRequest(caller.phoneNumber()));
            caller = lookup(userId, caller.phoneNumber());
        }

        return new CallerScreenResponse(
                caller,
                caller.blocked() ? "REJECT_CALL" : recommendation(caller.spamScore(), false),
                shouldAutoBlock,
                policyReason(caller, threshold, shouldAutoBlock));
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

    private String policyReason(CallerLookupResponse caller, int threshold, boolean autoBlocked) {
        if (autoBlocked) {
            return "Spam score met enterprise auto-block threshold " + threshold;
        }
        if (caller.blocked()) {
            return "Number is already on the user's blocklist";
        }
        if (caller.verifiedBusiness()) {
            return "Verified business caller bypasses automatic blocking";
        }
        if (caller.spamScore() >= 75) {
            return "High-risk caller should be warned and reviewed";
        }
        if (caller.spamScore() >= 40) {
            return "Medium-risk caller should trigger a warning";
        }
        return "Caller is below spam-risk policy thresholds";
    }

    private record CallerScreenBlockRequest(String phoneNumber) implements org.msominj.mycaller.blocking.BlockNumberRequest {
        @Override
        public String reason() {
            return "Enterprise auto-block policy";
        }
    }
}
