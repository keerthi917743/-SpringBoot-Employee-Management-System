package com.example.demo.overtime;

import java.math.BigDecimal;
import java.util.List;

public class OvertimeSummaryResponse {

    private final Long workerId;
    private final String workerName;
    private final int year;
    private final int month;
    private final BigDecimal totalOvertimeHours;
    private final BigDecimal amount;
    private final String settlementStatus;
    private final List<OvertimeBreakdownResponse> breakdown;

    public OvertimeSummaryResponse(Long workerId,
                                   String workerName,
                                   int year,
                                   int month,
                                   BigDecimal totalOvertimeHours,
                                   BigDecimal amount,
                                   String settlementStatus,
                                   List<OvertimeBreakdownResponse> breakdown) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.year = year;
        this.month = month;
        this.totalOvertimeHours = totalOvertimeHours;
        this.amount = amount;
        this.settlementStatus = settlementStatus;
        this.breakdown = breakdown;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSettlementStatus() {
        return settlementStatus;
    }

    public List<OvertimeBreakdownResponse> getBreakdown() {
        return breakdown;
    }
}
