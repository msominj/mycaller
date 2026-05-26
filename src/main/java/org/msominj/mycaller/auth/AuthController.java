
package org.msominj.mycaller.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withSession(authService.register(request));
    }

    @PutMapping("/me")
    public AuthResponse updateProfile(@RequestHeader(name = "Authorization", required = false) String authorization,
                                     @CookieValue(name = "mycaller_token", required = false) String sessionToken,
                                     @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(tokenFrom(authorization, sessionToken), request);
    }

    @PostMapping("/otp")
    OtpResponse requestOtp(@Valid @RequestBody OtpRequest request) {
        return authService.requestOtp(request);
    }

    @PostMapping("/verify")
    ResponseEntity<AuthResponse> verifyOtp(@Valid @RequestBody OtpVerificationRequest request) {
        return withSession(authService.verifyOtp(request));
    }

    @PostMapping("/social")
    ResponseEntity<AuthResponse> socialLogin(@Valid @RequestBody SocialLoginRequest request) {
        return withSession(authService.socialLogin(request));
    }
    // Unsubscribe endpoint
    @PostMapping("/unsubscribe")
    public AuthResponse unsubscribe(@Valid @RequestBody OtpVerificationRequest request) {
        return authService.unsubscribe(request);
    }

    // Resubscribe endpoint (optional, for users who want to rejoin)
    @PostMapping("/resubscribe")
    public AuthResponse resubscribe(@Valid @RequestBody OtpVerificationRequest request) {
        return authService.resubscribe(request);
    }

    @GetMapping("/me")
    public AuthResponse me(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @CookieValue(name = "mycaller_token", required = false) String sessionToken) {
        return authService.profileFromToken(tokenFrom(authorization, sessionToken));
    }

    @PostMapping("/unsubscribe/me")
    public AuthResponse unsubscribeMe(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @CookieValue(name = "mycaller_token", required = false) String sessionToken) {
        return authService.unsubscribeByToken(tokenFrom(authorization, sessionToken));
    }

    @PostMapping("/resubscribe/me")
    public AuthResponse resubscribeMe(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @CookieValue(name = "mycaller_token", required = false) String sessionToken) {
        return authService.resubscribeByToken(tokenFrom(authorization, sessionToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie = ResponseCookie.from("mycaller_token", "")
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .httpOnly(false)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    private ResponseEntity<AuthResponse> withSession(AuthResponse response) {
        ResponseCookie cookie = ResponseCookie.from("mycaller_token", response.token())
                .path("/")
                .maxAge(60L * 60L * 24L)
                .sameSite("Lax")
                .httpOnly(false)
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
    }

    private String tokenFrom(String authorization, String sessionToken) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        if (authorization != null && !authorization.isBlank()) {
            return authorization;
        }
        return sessionToken;
    }
}
