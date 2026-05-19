package org.msominj.mycaller.blocking;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedNumberRepository extends JpaRepository<BlockedNumberEntity, Long> {

    boolean existsByUserIdAndPhoneNumber(String userId, String phoneNumber);
}
