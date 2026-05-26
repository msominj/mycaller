package org.msominj.mycaller.reporting;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CallLogService {

    private final CallLogRepository callLogRepository;

    public CallLogService(CallLogRepository callLogRepository) {
        this.callLogRepository = callLogRepository;
    }

    @Transactional
    public CallLogResponse record(CallLogRequest request, String userPhone) {
        Instant ts = request.timestamp() == null || request.timestamp().isBlank()
                ? Instant.now()
                : Instant.parse(request.timestamp());
        CallLogEntity entity = new CallLogEntity(
                request.phoneNumber(),
                request.callerName(),
                ts,
                request.direction(),
                request.source(),
                userPhone
        );
        CallLogEntity saved = callLogRepository.save(entity);
        return new CallLogResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CallLogResponse> recentForUser(String userPhone) {
        return callLogRepository.findTop100ByUserPhoneOrderByTimestampDesc(userPhone).stream()
                .map(CallLogResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CallLogResponse> recentGlobal() {
        return callLogRepository.findTop100ByOrderByTimestampDesc().stream().map(CallLogResponse::new).toList();
    }
}
