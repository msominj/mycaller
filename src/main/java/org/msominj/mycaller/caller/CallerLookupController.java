package org.msominj.mycaller.caller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/callers")
public class CallerLookupController {

    private final CallerLookupService callerLookupService;

    public CallerLookupController(CallerLookupService callerLookupService) {
        this.callerLookupService = callerLookupService;
    }

    @GetMapping("/lookup")
    CallerLookupResponse lookup(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @RequestParam String phoneNumber) {
        return callerLookupService.lookup(userId, phoneNumber);
    }
}
