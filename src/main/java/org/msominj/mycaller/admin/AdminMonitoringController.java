package org.msominj.mycaller.admin;

import java.util.List;

import org.msominj.mycaller.reporting.SpamReputationService;
import org.msominj.mycaller.reporting.SpamReputationService.TopSpamNumber;
import org.msominj.mycaller.reporting.SpamOverview;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminMonitoringController {

    private final SpamReputationService spamReputationService;

    public AdminMonitoringController(SpamReputationService spamReputationService) {
        this.spamReputationService = spamReputationService;
    }

    @GetMapping("/spam/top")
    List<TopSpamNumber> topSpamNumbers() {
        return spamReputationService.topSpamNumbers();
    }

    @GetMapping("/spam/overview")
    SpamOverview spamOverview() {
        return spamReputationService.overview();
    }
}
