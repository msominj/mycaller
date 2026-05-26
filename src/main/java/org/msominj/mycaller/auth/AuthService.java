
package org.msominj.mycaller.auth;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final OtpChallengeRepository otpChallengeRepository;
    private final UserAccountRepository userAccountRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            OtpChallengeRepository otpChallengeRepository,
            UserAccountRepository userAccountRepository) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.otpChallengeRepository = otpChallengeRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userAccountRepository.findByEmail(email).isPresent() || userAccountRepository.findByPhoneNumber(email).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        UserAccountEntity user = new UserAccountEntity(UUID.randomUUID(), email, "", Instant.now());
        user.updateProfile(request.name().trim(), email, request.avatar() != null ? request.avatar().trim() : "");
        user.markAuthProvider("EMAIL", Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, tokenFor(user));
    }

    @Transactional
    public AuthResponse updateProfile(String token, UpdateProfileRequest request) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }
        String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 3);
        String userIdStr = parts[0];
        UUID userId = UUID.fromString(userIdStr);
        UserAccountEntity user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.updateProfile(request.name(), request.email(), request.avatar() != null ? request.avatar() : "");
        userAccountRepository.save(user);
        return responseFor(user, token);
    }

    @Transactional
    public OtpResponse requestOtp(OtpRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        String devOtp = otp;
        OtpChallengeEntity challenge = otpChallengeRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> new OtpChallengeEntity(phoneNumber, otp, Instant.now()));
        challenge.refresh(otp, Instant.now());
        otpChallengeRepository.save(challenge);
        return new OtpResponse(phoneNumber, "SENT", devOtp);
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerificationRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        // Find OTP challenge
        OtpChallengeEntity challenge = otpChallengeRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("OTP challenge not found"));
        if (!challenge.getOtp().equals(request.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }
        // Find or create user
        UserAccountEntity user = userAccountRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> new UserAccountEntity(UUID.randomUUID(), phoneNumber, request.deviceId(), Instant.now()));
        user.linkDevice(request.deviceId(), Instant.now());
        user.markAuthProvider("PHONE", Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, tokenFor(user));
    }

    @Transactional
    public AuthResponse socialLogin(SocialLoginRequest request) {
        String email = request.email().trim().toLowerCase();
        String provider = request.provider().trim().toUpperCase();
        UserAccountEntity user = userAccountRepository.findByEmail(email)
                .or(() -> userAccountRepository.findByPhoneNumber(email))
                .orElseGet(() -> new UserAccountEntity(UUID.randomUUID(), email, "web-social", Instant.now()));
        user.updateProfile(request.name().trim(), email, request.avatar() != null ? request.avatar().trim() : "");
        user.linkDevice(provider.toLowerCase() + "-web", Instant.now());
        user.markAuthProvider(provider, Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, tokenFor(user));
    }

    @Transactional
    public AuthResponse unsubscribe(OtpVerificationRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        UserAccountEntity user = userAccountRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.unsubscribe(Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, tokenFor(user));
    }

    @Transactional
    public AuthResponse resubscribe(OtpVerificationRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        UserAccountEntity user = userAccountRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.resubscribe(Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, tokenFor(user));
    }

    public AuthResponse profileFromToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }
        String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 3);
        UUID userId = UUID.fromString(parts[0]);
        UserAccountEntity user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return responseFor(user, token);
    }

    @Transactional
    public AuthResponse unsubscribeByToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }
        String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 3);
        UUID userId = UUID.fromString(parts[0]);
        UserAccountEntity user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.unsubscribe(Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, token);
    }

    @Transactional
    public AuthResponse resubscribeByToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }
        String decoded = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        String[] parts = decoded.split(":", 3);
        UUID userId = UUID.fromString(parts[0]);
        UserAccountEntity user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.resubscribe(Instant.now());
        userAccountRepository.save(user);
        return responseFor(user, token);
    }

    private AuthResponse responseFor(UserAccountEntity user, String token) {
        return new AuthResponse(
                user.getId().toString(),
                user.getPhoneNumber(),
                user.getDeviceId(),
                token,
                user.getStatus().name(),
                user.getName(),
                user.getEmail(),
                user.getAvatar(),
                user.getAuthProvider());
    }

    private String tokenFor(UserAccountEntity user) {
        return Base64.getUrlEncoder().encodeToString(
                (user.getId() + ":" + user.getPhoneNumber() + ":" + user.getDeviceId()).getBytes(StandardCharsets.UTF_8));
    }
}
