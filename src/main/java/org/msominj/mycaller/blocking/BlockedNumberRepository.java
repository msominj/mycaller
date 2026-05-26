package org.msominj.mycaller.blocking;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedNumberRepository extends JpaRepository<BlockedNumberEntity, Long> {

    boolean existsByUserIdAndPhoneNumber(String userId, String phoneNumber);

    List<BlockedNumberEntity> findByUserId(String userId);

    void deleteByUserIdAndPhoneNumber(String userId, String phoneNumber);
}
