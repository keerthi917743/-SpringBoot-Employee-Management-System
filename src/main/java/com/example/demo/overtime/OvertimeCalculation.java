package com.example.demo.overtime;

import java.math.BigDecimal;

public class OvertimeCalculation {

    private final BigDecimal overtimeHours;
    private final BigDecimal effectiveOvertimeRate;
    private final BigDecimal amount;

    public OvertimeCalculation(BigDecimal overtimeHours,
                               BigDecimal effectiveOvertimeRate,
                               BigDecimal amount) {
        this.overtimeHours = overtimeHours;
        this.effectiveOvertimeRate = effectiveOvertimeRate;
        this.amount = amount;
    }

    public BigDecimal getOvertimeHours() {
        return overtimeHours;
    }

    public BigDecimal getEffectiveOvertimeRate() {
        return effectiveOvertimeRate;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
