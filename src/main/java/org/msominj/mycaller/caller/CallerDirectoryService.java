package org.msominj.mycaller.caller;

import java.util.Optional;

import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.springframework.stereotype.Service;

@Service
public class CallerDirectoryService {

    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final CallerIdentityRepository callerIdentityRepository;

    public CallerDirectoryService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            CallerIdentityRepository callerIdentityRepository) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.callerIdentityRepository = callerIdentityRepository;
    }

    public Optional<CallerIdentity> findByPhoneNumber(String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        return callerIdentityRepository.findByPhoneNumber(normalizedPhoneNumber)
                .map(identity -> new CallerIdentity(
                        identity.getPhoneNumber(),
                        identity.getCallerName(),
                        identity.getBusinessName(),
                        identity.getBusinessCategory(),
                        identity.isVerifiedBusiness()));
    }
}
