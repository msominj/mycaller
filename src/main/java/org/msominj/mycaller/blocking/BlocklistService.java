package org.msominj.mycaller.blocking;

import java.time.Instant;
import java.util.List;

import org.msominj.mycaller.common.PhoneNumberNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
public class BlocklistService {

    private final PhoneNumberNormalizer phoneNumberNormalizer;
    private final BlockedNumberRepository blockedNumberRepository;
    private final BlockUnblockAuditRepository auditRepository;

    public BlocklistService(
            PhoneNumberNormalizer phoneNumberNormalizer,
            BlockedNumberRepository blockedNumberRepository,
            BlockUnblockAuditRepository auditRepository) {
        this.phoneNumberNormalizer = phoneNumberNormalizer;
        this.blockedNumberRepository = blockedNumberRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public BlockNumberResponse block(String userId, BlockNumberRequest request) {
        String phoneNumber = phoneNumberNormalizer.normalize(request.phoneNumber());
        String reason = request.reason();
        Instant blockedAt = Instant.now();
        if (!blockedNumberRepository.existsByUserIdAndPhoneNumber(userId, phoneNumber)) {
            blockedNumberRepository.save(new BlockedNumberEntity(userId, phoneNumber, blockedAt));
        }
        auditRepository.save(new BlockUnblockAuditEntity(userId, phoneNumber, true, blockedAt, reason));
        return new BlockNumberResponse(userId, phoneNumber, true, blockedAt);
    }

    @Transactional
    public BulkBlockNumberResponse blockBulk(String userId, BulkBlockNumberRequest request) {
        List<BlockNumberResponse> blocked = request.phoneNumbers().stream()
                .map(phoneNumber -> block(userId, new BulkBlockRequest(phoneNumber, request.reason())))
                .toList();
        return new BulkBlockNumberResponse(userId, request.phoneNumbers().size(), blocked.size(), blocked);
    }

    @Transactional
    public BlockNumberResponse unblock(String userId, String phoneNumber, String reason) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        blockedNumberRepository.deleteByUserIdAndPhoneNumber(userId, normalizedPhoneNumber);
        auditRepository.save(new BlockUnblockAuditEntity(userId, normalizedPhoneNumber, false, Instant.now(), reason));
        return new BlockNumberResponse(userId, normalizedPhoneNumber, false, null);
    }
    @Transactional(readOnly = true)
    public List<BlockUnblockAuditDTO> getAuditHistory(String userId) {
        return auditRepository.findByUserId(userId).stream()
                .map(e -> new BlockUnblockAuditDTO(e.getUserId(), e.getPhoneNumber(), e.isBlocked(), e.getEventAt(), e.getReason()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BlockNumberResponse> findBlocked(String userId) {
        return blockedNumberRepository.findByUserId(userId).stream()
                .map(entity -> new BlockNumberResponse(userId, entity.getPhoneNumber(), true, entity.getBlockedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isBlocked(String userId, String phoneNumber) {
        String normalizedPhoneNumber = phoneNumberNormalizer.normalize(phoneNumber);
        return blockedNumberRepository.existsByUserIdAndPhoneNumber(userId, normalizedPhoneNumber);
    }

    private record BulkBlockRequest(String phoneNumber, String reason) implements BlockNumberRequest {
    }
}
