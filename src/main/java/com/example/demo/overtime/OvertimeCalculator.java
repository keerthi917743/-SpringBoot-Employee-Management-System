package com.example.demo.overtime;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class OvertimeCalculator {

    private static final BigDecimal STANDARD_SHIFT_HOURS = BigDecimal.valueOf(8);
    private static final BigDecimal FIRST_TIER_LIMIT_HOURS = BigDecimal.valueOf(2);
    private static final BigDecimal FIRST_TIER_MULTIPLIER = BigDecimal.valueOf(1.5);
    private static final BigDecimal SECOND_TIER_MULTIPLIER = BigDecimal.valueOf(2);

    public BigDecimal calculateOvertimeHours(BigDecimal totalHoursWorked) {
        BigDecimal overtimeHours = totalHoursWorked.subtract(STANDARD_SHIFT_HOURS);
        if (overtimeHours.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return overtimeHours.setScale(2, RoundingMode.HALF_UP);
    }

    public OvertimeCalculation calculate(BigDecimal dailyWageRate, BigDecimal payableOvertimeHours) {
        BigDecimal normalizedHours = payableOvertimeHours.setScale(2, RoundingMode.HALF_UP);
        if (normalizedHours.compareTo(BigDecimal.ZERO) <= 0) {
            return new OvertimeCalculation(
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
            );
        }

        BigDecimal hourlyRate = dailyWageRate.divide(STANDARD_SHIFT_HOURS, 4, RoundingMode.HALF_UP);
        BigDecimal firstTierHours = min(normalizedHours, FIRST_TIER_LIMIT_HOURS);
        BigDecimal secondTierHours = normalizedHours.subtract(firstTierHours);

        BigDecimal firstTierAmount = firstTierHours
                .multiply(hourlyRate)
                .multiply(FIRST_TIER_MULTIPLIER);
        BigDecimal secondTierAmount = secondTierHours
                .multiply(hourlyRate)
                .multiply(SECOND_TIER_MULTIPLIER);

        BigDecimal amount = firstTierAmount
                .add(secondTierAmount)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal effectiveRate = amount.divide(normalizedHours, 2, RoundingMode.HALF_UP);

        return new OvertimeCalculation(normalizedHours, effectiveRate, amount);
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }
}
