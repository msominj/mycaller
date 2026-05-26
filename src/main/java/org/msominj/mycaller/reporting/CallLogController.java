package org.msominj.mycaller.reporting;

import java.util.List;

import org.msominj.mycaller.auth.AuthResponse;
import org.msominj.mycaller.auth.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/calls")
public class CallLogController {

    private final CallLogService callLogService;
    private final AuthService authService;

    public CallLogController(CallLogService callLogService, AuthService authService) {
        this.callLogService = callLogService;
        this.authService = authService;
    }

    @PostMapping
    public CallLogResponse recordCall(@Valid @RequestBody CallLogRequest request,
                                      @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        String userPhone = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                AuthResponse profile = authService.profileFromToken(token);
                userPhone = profile.phoneNumber();
            } catch (Exception e) {
                // ignore - treat as anonymous
            }
        }
        return callLogService.record(request, userPhone);
    }

    @GetMapping
    public List<CallLogResponse> recentCalls(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                AuthResponse profile = authService.profileFromToken(token);
                return callLogService.recentForUser(profile.phoneNumber());
            } catch (Exception e) {
                // fallthrough to global view
            }
        }
        return callLogService.recentGlobal();
    }
}
