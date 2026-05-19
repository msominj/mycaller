package org.msominj.mycaller.blocking;

import java.time.Instant;

import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BlocklistService {

    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final BlockedNumberRepository blockedNumberRepository;

    public BlocklistService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            BlockedNumberRepository blockedNumberRepository) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.blockedNumberRepository = blockedNumberRepository;
    }

    @Transactional
    public BlockNumberResponse block(String userId, BlockNumberRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        if (!blockedNumberRepository.existsByUserIdAndPhoneNumber(userId, phoneNumber)) {
            blockedNumberRepository.save(new BlockedNumberEntity(userId, phoneNumber, Instant.now()));
        }
        return new BlockNumberResponse(userId, phoneNumber, true);
    }

    @Transactional(readOnly = true)
    public boolean isBlocked(String userId, String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        return blockedNumberRepository.existsByUserIdAndPhoneNumber(userId, normalizedPhoneNumber);
    }
}
