package org.msominj.mycaller.reporting;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class SpamReportController {

    private final SpamReputationService spamReputationService;

    public SpamReportController(SpamReputationService spamReputationService) {
        this.spamReputationService = spamReputationService;
    }

    @PostMapping
    SpamReportResponse reportSpam(@Valid @RequestBody SpamReportRequest request) {
        return spamReputationService.report(request);
    }
}
