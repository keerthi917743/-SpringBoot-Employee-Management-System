package com.example.demo.redis;

import com.example.demo.attendance.WorkerClockedInEvent;
import com.example.demo.attendance.WorkerClockedOutEvent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@AllArgsConstructor
@Component
public class ActiveWorkerRedisEventListener {

    private final ActiveWorkerRedisService activeWorkerRedisService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void storeActiveWorker(WorkerClockedInEvent event) {
        activeWorkerRedisService.storeActiveWorker(new ActiveWorkerResponse(
                event.getWorkerId(),
                event.getWorkerName(),
                event.getSiteName(),
                event.getClockInTime()
        ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void removeActiveWorker(WorkerClockedOutEvent event) {
        activeWorkerRedisService.removeActiveWorker(event.getWorkerId());
    }
}
