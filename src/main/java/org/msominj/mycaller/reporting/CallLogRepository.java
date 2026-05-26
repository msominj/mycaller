package org.msominj.mycaller.reporting;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CallLogRepository extends JpaRepository<CallLogEntity, Long> {
    List<CallLogEntity> findTop100ByUserPhoneOrderByTimestampDesc(String userPhone);
    List<CallLogEntity> findTop100ByOrderByTimestampDesc();
}
