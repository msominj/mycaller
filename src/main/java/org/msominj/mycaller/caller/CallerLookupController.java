package org.msominj.mycaller.caller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PostMapping("/screen")
    CallerScreenResponse screen(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody CallerScreenRequest request) {
        return callerLookupService.screen(userId, request);
    }
}
