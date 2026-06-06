package com.example.demo.attendance;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AttendanceResponse {

    private final Long id;
    private final Long workerId;
    private final String workerName;
    private final Long siteId;
    private final String siteName;
    private final LocalDateTime clockIn;
    private final LocalDateTime clockOut;
    private final BigDecimal totalHoursWorked;
    private final BigDecimal overtimeHours;
    private final Boolean flagged;

    public AttendanceResponse(Long id,
                              Long workerId,
                              String workerName,
                              Long siteId,
                              String siteName,
                              LocalDateTime clockIn,
                              LocalDateTime clockOut,
                              BigDecimal totalHoursWorked,
                              BigDecimal overtimeHours,
                              Boolean flagged) {
        this.id = id;
        this.workerId = workerId;
        this.workerName = workerName;
        this.siteId = siteId;
        this.siteName = siteName;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.totalHoursWorked = totalHoursWorked;
        this.overtimeHours = overtimeHours;
        this.flagged = flagged;
    }

    public Long getId() {
        return id;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public Long getSiteId() {
        return siteId;
    }

    public String getSiteName() {
        return siteName;
    }

    public LocalDateTime getClockIn() {
        return clockIn;
    }

    public LocalDateTime getClockOut() {
        return clockOut;
    }

    public BigDecimal getTotalHoursWorked() {
        return totalHoursWorked;
    }

    public BigDecimal getOvertimeHours() {
        return overtimeHours;
    }

    public Boolean getFlagged() {
        return flagged;
    }
}
