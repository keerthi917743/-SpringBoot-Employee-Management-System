package com.example.demo.attendance;

public class WorkerClockedOutEvent {

    private final Long workerId;

    public WorkerClockedOutEvent(Long workerId) {
        this.workerId = workerId;
    }

    public Long getWorkerId() {
        return workerId;
    }
}
