package org.msominj.mycaller.blocking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BlockUnblockAuditRepository extends JpaRepository<BlockUnblockAuditEntity, Long> {
    List<BlockUnblockAuditEntity> findByPhoneNumber(String phoneNumber);
    List<BlockUnblockAuditEntity> findByUserId(String userId);
    List<BlockUnblockAuditEntity> findByBlocked(boolean blocked);
}
