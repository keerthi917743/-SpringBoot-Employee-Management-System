package com.example.demo.overtime;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OvertimeBreakdownResponse {

    private final Long attendanceId;
    private final LocalDate date;
    private final BigDecimal overtimeHours;
    private final BigDecimal overtimeRate;
    private final BigDecimal amount;
    private final SettlementStatus settlementStatus;

    public OvertimeBreakdownResponse(Long attendanceId,
                                     LocalDate date,
                                     BigDecimal overtimeHours,
                                     BigDecimal overtimeRate,
                                     BigDecimal amount,
                                     SettlementStatus settlementStatus) {
        this.attendanceId = attendanceId;
        this.date = date;
        this.overtimeHours = overtimeHours;
        this.overtimeRate = overtimeRate;
        this.amount = amount;
        this.settlementStatus = settlementStatus;
    }

    public Long getAttendanceId() {
        return attendanceId;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getOvertimeHours() {
        return overtimeHours;
    }

    public BigDecimal getOvertimeRate() {
        return overtimeRate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public SettlementStatus getSettlementStatus() {
        return settlementStatus;
    }
}
