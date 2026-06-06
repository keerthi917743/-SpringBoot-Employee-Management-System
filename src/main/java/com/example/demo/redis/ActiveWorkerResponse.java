package com.example.demo.redis;

import java.time.LocalDateTime;

public class ActiveWorkerResponse {

    private Long workerId;
    private String workerName;
    private String siteName;
    private LocalDateTime clockInTime;

    public ActiveWorkerResponse() {
    }

    public ActiveWorkerResponse(Long workerId,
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

    public void setWorkerId(Long workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public LocalDateTime getClockInTime() {
        return clockInTime;
    }

    public void setClockInTime(LocalDateTime clockInTime) {
        this.clockInTime = clockInTime;
    }
}
