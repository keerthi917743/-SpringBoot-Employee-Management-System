package com.example.demo.overtime;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OvertimeCalculatorTest {

    private final OvertimeCalculator overtimeCalculator = new OvertimeCalculator();

    @Test
    void calculatesTieredOvertimeAmountForTwelveHourShift() {
        BigDecimal overtimeHours = overtimeCalculator.calculateOvertimeHours(BigDecimal.valueOf(12));

        OvertimeCalculation calculation = overtimeCalculator.calculate(
                BigDecimal.valueOf(800),
                overtimeHours
        );

        assertThat(overtimeHours).isEqualByComparingTo("4.00");
        assertThat(calculation.getOvertimeHours()).isEqualByComparingTo("4.00");
        assertThat(calculation.getEffectiveOvertimeRate()).isEqualByComparingTo("175.00");
        assertThat(calculation.getAmount()).isEqualByComparingTo("700.00");
    }

    @Test
    void returnsZeroOvertimeWhenShiftIsEightHoursOrLess() {
        BigDecimal overtimeHours = overtimeCalculator.calculateOvertimeHours(BigDecimal.valueOf(8));

        assertThat(overtimeHours).isEqualByComparingTo("0.00");
    }
}
