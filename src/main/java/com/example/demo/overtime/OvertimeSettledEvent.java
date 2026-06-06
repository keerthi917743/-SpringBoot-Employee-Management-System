package com.example.demo.overtime;

import java.math.BigDecimal;
import java.time.YearMonth;

public class OvertimeSettledEvent {

    private final Long workerId;
    private final String workerName;
    private final String workerPhone;
    private final YearMonth settlementMonth;
    private final BigDecimal totalPayout;

    public OvertimeSettledEvent(Long workerId,
                                String workerName,
                                String workerPhone,
                                YearMonth settlementMonth,
                                BigDecimal totalPayout) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerPhone = workerPhone;
        this.settlementMonth = settlementMonth;
        this.totalPayout = totalPayout;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getWorkerPhone() {
        return workerPhone;
    }

    public YearMonth getSettlementMonth() {
        return settlementMonth;
    }

    public BigDecimal getTotalPayout() {
        return totalPayout;
    }
}
