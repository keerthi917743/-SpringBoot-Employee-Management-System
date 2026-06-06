package com.example.demo.attendance;

import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Setter
public class ClockInRequest {

    @NotNull
    private Long workerId;

    @NotNull
    private Long siteId;

    private LocalDateTime clockInTime;

    public Long getWorkerId() {
        return workerId;
    }

    public Long getSiteId() {
        return siteId;
    }

    public LocalDateTime getClockInTime() {
        return clockInTime;
    }
}
