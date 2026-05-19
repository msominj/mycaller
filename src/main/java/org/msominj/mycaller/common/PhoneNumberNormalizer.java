package org.msominj.mycaller.common;

import org.springframework.stereotype.Component;

@Component
public class PhoneNumberNormalizer {

    public String normalize(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Phone number is required");
        }

        String normalized = phoneNumber.trim().replaceAll("[\\s().-]", "");
        if (!normalized.matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Phone number must contain 7 to 15 digits and may start with +");
        }
        return normalized;
    }
}
