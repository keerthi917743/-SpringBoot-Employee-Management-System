package com.example.demo.overtime;

import java.math.BigDecimal;
import java.util.List;

public class SettlementResponse {

    private final Long workerId;
    private final String workerName;
    private final int year;
    private final int month;
    private final BigDecimal totalOvertimeHours;
    private final BigDecimal totalPayout;
    private final SettlementStatus settlementStatus;
    private final List<Long> settledEntryIds;

    public SettlementResponse(Long workerId,
                              String workerName,
                              int year,
                              int month,
                              BigDecimal totalOvertimeHours,
                              BigDecimal totalPayout,
                              SettlementStatus settlementStatus,
                              List<Long> settledEntryIds) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.year = year;
        this.month = month;
        this.totalOvertimeHours = totalOvertimeHours;
        this.totalPayout = totalPayout;
        this.settlementStatus = settlementStatus;
        this.settledEntryIds = settledEntryIds;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public BigDecimal getTotalOvertimeHours() {
        return totalOvertimeHours;
    }

    public BigDecimal getTotalPayout() {
        return totalPayout;
    }

    public SettlementStatus getSettlementStatus() {
        return settlementStatus;
    }

    public List<Long> getSettledEntryIds() {
        return settledEntryIds;
    }
}
