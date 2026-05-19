package org.msominj.mycaller.reporting;

public record SpamReportResponse(String phoneNumber, SpamCategory category, int totalReports, int spamScore) {
}
