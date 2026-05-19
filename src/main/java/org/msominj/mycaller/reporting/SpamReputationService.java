package org.msominj.mycaller.reporting;

import java.util.Comparator;
import java.util.List;

import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpamReputationService {

    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final SpamReportRepository spamReportRepository;

    public SpamReputationService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            SpamReportRepository spamReportRepository) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.spamReportRepository = spamReportRepository;
    }

    @Transactional
    public SpamReportResponse report(SpamReportRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        spamReportRepository.save(new SpamReportEntity(phoneNumber, request.category(), request.notes(), java.time.Instant.now()));
        int totalReports = spamReportRepository.countByPhoneNumber(phoneNumber);
        return new SpamReportResponse(phoneNumber, request.category(), totalReports, calculateScore(totalReports));
    }

    @Transactional(readOnly = true)
    public SpamReputation reputationFor(String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        int totalReports = spamReportRepository.countByPhoneNumber(normalizedPhoneNumber);
        int spamScore = calculateScore(totalReports);
        return new SpamReputation(totalReports, spamScore, riskLevel(spamScore));
    }

    @Transactional(readOnly = true)
    public List<TopSpamNumber> topSpamNumbers() {
        return spamReportRepository.findTopReportedNumbers(PageRequest.of(0, 20)).stream()
                .sorted(Comparator.comparingLong(SpamReportSummary::reports).reversed())
                .map(entry -> {
                    int score = calculateScore(Math.toIntExact(entry.reports()));
                    return new TopSpamNumber(entry.phoneNumber(), entry.reports(), score, riskLevel(score));
                })
                .toList();
    }

    private int calculateScore(int totalReports) {
        return Math.min(100, totalReports * 25);
    }

    private String riskLevel(int spamScore) {
        if (spamScore >= 75) {
            return "HIGH";
        }
        if (spamScore >= 40) {
            return "MEDIUM";
        }
        if (spamScore > 0) {
            return "LOW";
        }
        return "NONE";
    }

    public record TopSpamNumber(String phoneNumber, long reports, int spamScore, String riskLevel) {
    }
}
