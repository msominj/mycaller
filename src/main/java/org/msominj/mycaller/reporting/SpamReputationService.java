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
        int totalSpamReports = spamReportRepository.countByPhoneNumberAndCategoryNot(phoneNumber, SpamCategory.LEGIT);
        int totalLegitReports = spamReportRepository.countByPhoneNumberAndCategory(phoneNumber, SpamCategory.LEGIT);
        return new SpamReportResponse(phoneNumber, request.category(), totalReports, calculateScore(totalSpamReports, totalLegitReports));
    }

    @Transactional(readOnly = true)
    public SpamReputation reputationFor(String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        int totalSpamReports = spamReportRepository.countByPhoneNumberAndCategoryNot(normalizedPhoneNumber, SpamCategory.LEGIT);
        int totalLegitReports = spamReportRepository.countByPhoneNumberAndCategory(normalizedPhoneNumber, SpamCategory.LEGIT);
        int spamScore = calculateScore(totalSpamReports, totalLegitReports);
        int totalReports = totalSpamReports + totalLegitReports;
        return new SpamReputation(totalReports, spamScore, riskLevel(spamScore));
    }

    @Transactional(readOnly = true)
    public List<TopSpamNumber> topSpamNumbers() {
        return spamReportRepository.findTopSpamNumbers(PageRequest.of(0, 20), SpamCategory.LEGIT).stream()
                .sorted(Comparator.comparingLong(SpamReportSummary::reports).reversed())
                .map(entry -> {
                    int score = calculateScore(Math.toIntExact(entry.reports()), 0);
                    return new TopSpamNumber(entry.phoneNumber(), entry.reports(), score, riskLevel(score));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SpamOverview overview() {
        List<TopSpamNumber> numbers = topSpamNumbers();
        long highRiskNumbers = numbers.stream().filter(number -> "HIGH".equals(number.riskLevel())).count();
        long mediumRiskNumbers = numbers.stream().filter(number -> "MEDIUM".equals(number.riskLevel())).count();
        long lowRiskNumbers = numbers.stream().filter(number -> "LOW".equals(number.riskLevel())).count();
        return new SpamOverview(
                spamReportRepository.count(),
                spamReportRepository.countDistinctPhoneNumbers(),
                highRiskNumbers,
                mediumRiskNumbers,
                lowRiskNumbers);
    }

    private int calculateScore(int totalSpamReports, int totalLegitReports) {
        int rawScore = Math.max(0, totalSpamReports * 25 - totalLegitReports * 20);
        return Math.min(100, rawScore);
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
