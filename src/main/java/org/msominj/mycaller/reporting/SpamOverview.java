package org.msominj.mycaller.reporting;

public record SpamOverview(
        long totalReports,
        long distinctNumbers,
        long highRiskNumbers,
        long mediumRiskNumbers,
        long lowRiskNumbers) {
}
