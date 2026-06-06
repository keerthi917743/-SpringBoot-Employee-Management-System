package com.example.demo.attendance;

import java.time.LocalDateTime;

public class WorkerClockedInEvent {

    private final Long workerId;
    private final String workerName;
    private final String siteName;
    private final LocalDateTime clockInTime;

    public WorkerClockedInEvent(Long workerId,
                                String workerName,
                                String siteName,
                                LocalDateTime clockInTime) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.siteName = siteName;
        this.clockInTime = clockInTime;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getSiteName() {
        return siteName;
    }

    public LocalDateTime getClockInTime() {
        return clockInTime;
    }
}
