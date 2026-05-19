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
    public OtpResponse requestOtp(OtpRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        OtpChallengeEntity challenge = otpChallengeRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> new OtpChallengeEntity(phoneNumber, otp, Instant.now()));
        challenge.refresh(otp, Instant.now());
        otpChallengeRepository.save(challenge);
        return new OtpResponse(phoneNumber, "SENT", otp);
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerificationRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        OtpChallengeEntity challenge = otpChallengeRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid OTP"));
        if (!challenge.getOtp().equals(request.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        Instant now = Instant.now();
        UserAccountEntity user = userAccountRepository.findByPhoneNumber(phoneNumber)
                .map(existingUser -> {
                    existingUser.linkDevice(request.deviceId(), now);
                    return existingUser;
                })
                .orElseGet(() -> new UserAccountEntity(UUID.randomUUID(), phoneNumber, request.deviceId(), now));
        userAccountRepository.save(user);
        otpChallengeRepository.deleteByPhoneNumber(phoneNumber);

        String tokenPayload = user.getId() + ":" + user.getPhoneNumber() + ":" + Instant.now();
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(tokenPayload.getBytes(StandardCharsets.UTF_8));
        return new AuthResponse(user.getId().toString(), user.getPhoneNumber(), user.getDeviceId(), token);
    }
}
