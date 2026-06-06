package com.example.demo.attendance;

import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Setter
public class ClockOutRequest {

    @NotNull
    private Long workerId;

    private LocalDateTime clockOutTime;

    public Long getWorkerId() {
        return workerId;
    }

    public LocalDateTime getClockOutTime() {
        return clockOutTime;
    }
}
