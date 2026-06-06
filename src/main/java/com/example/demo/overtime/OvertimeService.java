package com.example.demo.overtime;

import com.example.demo.attendance.AttendanceLog;
import com.example.demo.exception.BadRequestApiException;
import com.example.demo.exception.ConflictApiException;
import com.example.demo.exception.NotFoundApiException;
import com.example.demo.worker.Worker;
import com.example.demo.worker.WorkerRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class OvertimeService {

    private static final BigDecimal MONTHLY_OVERTIME_CAP = BigDecimal.valueOf(60);

    private final OvertimeEntryRepository overtimeEntryRepository;
    private final WorkerRepository workerRepository;
    private final OvertimeCalculator overtimeCalculator;
    private final ApplicationEventPublisher eventPublisher;

    public OvertimeEntry createEntryForAttendance(AttendanceLog attendanceLog,
                                                  BigDecimal actualOvertimeHours) {
        if (actualOvertimeHours.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        Worker worker = attendanceLog.getWorker();
        LocalDate workDate = attendanceLog.getClockOut().toLocalDate();
        YearMonth workMonth = YearMonth.from(workDate);
        LocalDate from = workMonth.atDay(1);
        LocalDate to = workMonth.plusMonths(1).atDay(1);

        if (overtimeEntryRepository.existsByWorkerIdAndDateGreaterThanEqualAndDateLessThanAndSettlementStatus(
                worker.getId(), from, to, SettlementStatus.SETTLED)) {
            throw new ConflictApiException(
                    "OVERTIME_ALREADY_SETTLED",
                    "Settled overtime cannot be modified for " + workMonth
            );
        }

        BigDecimal usedHours = overtimeEntryRepository.sumOvertimeHoursForMonth(worker.getId(), from, to);
        if (usedHours == null) {
            usedHours = BigDecimal.ZERO;
        }
        BigDecimal remainingHours = MONTHLY_OVERTIME_CAP.subtract(usedHours);
        if (remainingHours.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal payableHours = min(actualOvertimeHours, remainingHours)
                .setScale(2, RoundingMode.HALF_UP);
        OvertimeCalculation calculation = overtimeCalculator.calculate(
                worker.getDailyWageRate(),
                payableHours
        );

        OvertimeEntry overtimeEntry = new OvertimeEntry();
        overtimeEntry.setWorker(worker);
        overtimeEntry.setAttendance(attendanceLog);
        overtimeEntry.setDate(workDate);
        overtimeEntry.setOvertimeHours(calculation.getOvertimeHours());
        overtimeEntry.setOvertimeRate(calculation.getEffectiveOvertimeRate());
        overtimeEntry.setAmount(calculation.getAmount());
        overtimeEntry.setSettlementStatus(SettlementStatus.PENDING);

        return overtimeEntryRepository.save(overtimeEntry);
    }

    @Transactional(readOnly = true)
    public OvertimeSummaryResponse getSummary(Long workerId, Integer year, String month) {
        Worker worker = getWorker(workerId);
        YearMonth targetMonth = resolveMonth(year, month, false);
        LocalDate from = targetMonth.atDay(1);
        LocalDate to = targetMonth.plusMonths(1).atDay(1);

        List<OvertimeEntry> entries = overtimeEntryRepository
                .findByWorkerIdAndDateGreaterThanEqualAndDateLessThanOrderByDateAsc(
                        workerId,
                        from,
                        to
                );

        BigDecimal totalHours = entries.stream()
                .map(OvertimeEntry::getOvertimeHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = entries.stream()
                .map(OvertimeEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        List<OvertimeBreakdownResponse> breakdown = entries.stream()
                .map(this::toBreakdownResponse)
                .collect(Collectors.toList());

        return new OvertimeSummaryResponse(
                worker.getId(),
                worker.getName(),
                targetMonth.getYear(),
                targetMonth.getMonthValue(),
                totalHours,
                totalAmount,
                resolveSettlementStatus(entries),
                breakdown
        );
    }

    @Transactional
    public SettlementResponse settleWorker(Long workerId, Integer year, String month) {
        Worker worker = getWorker(workerId);
        YearMonth targetMonth = resolveMonth(year, month, true);
        YearMonth currentMonth = YearMonth.now();

        if (!targetMonth.isBefore(currentMonth)) {
            throw new BadRequestApiException(
                    "CURRENT_MONTH_SETTLEMENT_NOT_ALLOWED",
                    "Current or future month overtime cannot be settled"
            );
        }

        LocalDate from = targetMonth.atDay(1);
        LocalDate to = targetMonth.plusMonths(1).atDay(1);

        if (overtimeEntryRepository.existsByWorkerIdAndDateGreaterThanEqualAndDateLessThanAndSettlementStatus(
                workerId, from, to, SettlementStatus.SETTLED)) {
            throw new ConflictApiException(
                    "OVERTIME_ALREADY_SETTLED",
                    "Overtime for " + targetMonth + " is already settled"
            );
        }

        List<OvertimeEntry> pendingEntries = overtimeEntryRepository
                .findByWorkerIdAndDateGreaterThanEqualAndDateLessThanAndSettlementStatusOrderByDateAsc(
                        workerId,
                        from,
                        to,
                        SettlementStatus.PENDING
                );

        if (pendingEntries.isEmpty()) {
            throw new NotFoundApiException(
                    "NO_PENDING_OVERTIME",
                    "No pending overtime found for " + targetMonth
            );
        }

        BigDecimal totalHours = pendingEntries.stream()
                .map(OvertimeEntry::getOvertimeHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPayout = pendingEntries.stream()
                .map(OvertimeEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        pendingEntries.forEach(entry -> entry.setSettlementStatus(SettlementStatus.SETTLED));
        List<OvertimeEntry> settledEntries = overtimeEntryRepository.saveAll(pendingEntries);

        eventPublisher.publishEvent(new OvertimeSettledEvent(
                worker.getId(),
                worker.getName(),
                worker.getPhone(),
                targetMonth,
                totalPayout
        ));

        List<Long> settledEntryIds = settledEntries.stream()
                .map(OvertimeEntry::getId)
                .collect(Collectors.toList());

        return new SettlementResponse(
                worker.getId(),
                worker.getName(),
                targetMonth.getYear(),
                targetMonth.getMonthValue(),
                totalHours,
                totalPayout,
                SettlementStatus.SETTLED,
                settledEntryIds
        );
    }

    private Worker getWorker(Long workerId) {
        return workerRepository.findById(workerId)
                .orElseThrow(() -> new NotFoundApiException(
                        "WORKER_NOT_FOUND",
                        "Worker with id " + workerId + " does not exist"
                ));
    }

    private YearMonth resolveMonth(Integer year, String month, boolean defaultToPreviousMonth) {
        if (year == null && (month == null || month.trim().isEmpty())) {
            YearMonth currentMonth = YearMonth.now();
            return defaultToPreviousMonth ? currentMonth.minusMonths(1) : currentMonth;
        }

        if (month != null && month.contains("-")) {
            if (year != null) {
                throw new BadRequestApiException(
                        "INVALID_MONTH",
                        "Use either month=YYYY-MM or year=YYYY&month=M, not both formats together"
                );
            }
            try {
                return YearMonth.parse(month);
            } catch (DateTimeParseException exception) {
                throw new BadRequestApiException(
                        "INVALID_MONTH",
                        "Month must use YYYY-MM format, for example 2026-05"
                );
            }
        }

        if (year == null || month == null || month.trim().isEmpty()) {
            throw new BadRequestApiException(
                    "INVALID_MONTH",
                    "Provide month=YYYY-MM or provide both year=YYYY and month=M"
            );
        }

        try {
            int monthNumber = Integer.parseInt(month);
            if (monthNumber < 1 || monthNumber > 12) {
                throw new NumberFormatException("Month outside range");
            }
            return YearMonth.of(year, monthNumber);
        } catch (NumberFormatException exception) {
            throw new BadRequestApiException(
                    "INVALID_MONTH",
                    "Month must be YYYY-MM, or numeric 1 to 12 when year is also provided"
            );
        }
    }

    private String resolveSettlementStatus(List<OvertimeEntry> entries) {
        if (entries.isEmpty()) {
            return "NONE";
        }

        boolean hasPending = entries.stream()
                .anyMatch(entry -> entry.getSettlementStatus() == SettlementStatus.PENDING);
        boolean hasSettled = entries.stream()
                .anyMatch(entry -> entry.getSettlementStatus() == SettlementStatus.SETTLED);

        if (hasPending && hasSettled) {
            return "MIXED";
        }
        if (hasPending) {
            return "PENDING";
        }
        return "SETTLED";
    }

    private OvertimeBreakdownResponse toBreakdownResponse(OvertimeEntry entry) {
        return new OvertimeBreakdownResponse(
                entry.getAttendance().getId(),
                entry.getDate(),
                entry.getOvertimeHours(),
                entry.getOvertimeRate(),
                entry.getAmount(),
                entry.getSettlementStatus()
        );
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }
}
