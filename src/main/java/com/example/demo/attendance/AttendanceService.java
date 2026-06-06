package com.example.demo.attendance;

import com.example.demo.exception.BadRequestApiException;
import com.example.demo.exception.ConflictApiException;
import com.example.demo.exception.NotFoundApiException;
import com.example.demo.overtime.OvertimeCalculator;
import com.example.demo.overtime.OvertimeService;
import com.example.demo.redis.ActiveWorkerRedisService;
import com.example.demo.redis.ActiveWorkerResponse;
import com.example.demo.site.Site;
import com.example.demo.site.SiteRepository;
import com.example.demo.worker.Worker;
import com.example.demo.worker.WorkerRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class AttendanceService {

    private static final BigDecimal FLAGGED_SHIFT_HOURS = BigDecimal.valueOf(16);
    private static final int MAX_PAGE_SIZE = 100;

    private final AttendanceLogRepository attendanceLogRepository;
    private final WorkerRepository workerRepository;
    private final SiteRepository siteRepository;
    private final OvertimeCalculator overtimeCalculator;
    private final OvertimeService overtimeService;
    private final ActiveWorkerRedisService activeWorkerRedisService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public AttendanceResponse clockIn(ClockInRequest request) {
        Worker worker = getWorker(request.getWorkerId());
        Site site = getSite(request.getSiteId());
        validateWorkerAndSiteAreActive(worker, site);

        LocalDateTime clockInTime = resolveRequestTime(request.getClockInTime());
        if (attendanceLogRepository.existsByWorkerIdAndClockOutIsNull(worker.getId())) {
            throw new ConflictApiException(
                    "DUPLICATE_CLOCK_IN",
                    "Worker already clocked in"
            );
        }

        AttendanceLog attendanceLog = new AttendanceLog();
        attendanceLog.setWorker(worker);
        attendanceLog.setSite(site);
        attendanceLog.setClockIn(clockInTime);
        attendanceLog.setTotalHoursWorked(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        attendanceLog.setOvertimeHours(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        attendanceLog.setFlagged(false);

        AttendanceLog savedLog = attendanceLogRepository.save(attendanceLog);
        eventPublisher.publishEvent(new WorkerClockedInEvent(
                worker.getId(),
                worker.getName(),
                site.getSiteName(),
                clockInTime
        ));

        return toResponse(savedLog);
    }

    @Transactional
    public AttendanceResponse clockOut(ClockOutRequest request) {
        AttendanceLog attendanceLog = attendanceLogRepository
                .findFirstByWorkerIdAndClockOutIsNullOrderByClockInDesc(request.getWorkerId())
                .orElseThrow(() -> new ConflictApiException(
                        "ACTIVE_ATTENDANCE_NOT_FOUND",
                        "Worker is not currently clocked in"
                ));

        LocalDateTime clockOutTime = resolveRequestTime(request.getClockOutTime());
        if (!clockOutTime.isAfter(attendanceLog.getClockIn())) {
            throw new BadRequestApiException(
                    "INVALID_CLOCK_OUT_TIME",
                    "Clock-out time must be after clock-in time"
            );
        }

        BigDecimal totalHoursWorked = calculateHours(attendanceLog.getClockIn(), clockOutTime);
        BigDecimal overtimeHours = overtimeCalculator.calculateOvertimeHours(totalHoursWorked);

        attendanceLog.setClockOut(clockOutTime);
        attendanceLog.setTotalHoursWorked(totalHoursWorked);
        attendanceLog.setOvertimeHours(overtimeHours);
        attendanceLog.setFlagged(totalHoursWorked.compareTo(FLAGGED_SHIFT_HOURS) > 0);

        AttendanceLog savedLog = attendanceLogRepository.save(attendanceLog);
        overtimeService.createEntryForAttendance(savedLog, overtimeHours);
        eventPublisher.publishEvent(new WorkerClockedOutEvent(request.getWorkerId()));

        return toResponse(savedLog);
    }

    public List<ActiveWorkerResponse> getActiveWorkers() {
        return activeWorkerRedisService.getActiveWorkers();
    }

    @Transactional(readOnly = true)
    public AttendanceLogPageResponse getLogs(Long workerId,
                                             LocalDate from,
                                             LocalDate to,
                                             int page,
                                             int size) {
        if (workerId != null && !workerRepository.existsById(workerId)) {
            throw new NotFoundApiException(
                    "WORKER_NOT_FOUND",
                    "Worker with id " + workerId + " does not exist"
            );
        }

        LocalDate effectiveFrom = from == null ? LocalDate.now().minusMonths(1) : from;
        LocalDate effectiveTo = to == null ? LocalDate.now() : to;
        if (effectiveFrom.isAfter(effectiveTo)) {
            throw new BadRequestApiException(
                    "INVALID_DATE_RANGE",
                    "From date must be before or equal to to date"
            );
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        PageRequest pageRequest = PageRequest.of(safePage, safeSize);

        Page<AttendanceLog> attendancePage = attendanceLogRepository.searchLogs(
                workerId,
                effectiveFrom.atStartOfDay(),
                LocalDateTime.of(effectiveTo, LocalTime.MAX),
                pageRequest
        );

        List<AttendanceResponse> content = attendancePage.getContent()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new AttendanceLogPageResponse(
                content,
                attendancePage.getNumber(),
                attendancePage.getSize(),
                attendancePage.getTotalElements(),
                attendancePage.getTotalPages(),
                attendancePage.isFirst(),
                attendancePage.isLast()
        );
    }

    private Worker getWorker(Long workerId) {
        return workerRepository.findById(workerId)
                .orElseThrow(() -> new NotFoundApiException(
                        "WORKER_NOT_FOUND",
                        "Worker with id " + workerId + " does not exist"
                ));
    }

    private Site getSite(Long siteId) {
        return siteRepository.findById(siteId)
                .orElseThrow(() -> new NotFoundApiException(
                        "SITE_NOT_FOUND",
                        "Site with id " + siteId + " does not exist"
                ));
    }

    private void validateWorkerAndSiteAreActive(Worker worker, Site site) {
        if (Boolean.FALSE.equals(worker.getActive())) {
            throw new BadRequestApiException(
                    "WORKER_INACTIVE",
                    "Worker is not active"
            );
        }

        if (Boolean.FALSE.equals(site.getActive())) {
            throw new BadRequestApiException(
                    "SITE_INACTIVE",
                    "Site is not active"
            );
        }
    }

    private LocalDateTime resolveRequestTime(LocalDateTime requestedTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime effectiveTime = requestedTime == null ? now : requestedTime;
        if (effectiveTime.isAfter(now)) {
            throw new BadRequestApiException(
                    "FUTURE_TIME_NOT_ALLOWED",
                    "Attendance time cannot be in the future"
            );
        }
        return effectiveTime;
    }

    private BigDecimal calculateHours(LocalDateTime clockIn, LocalDateTime clockOut) {
        long minutesWorked = Duration.between(clockIn, clockOut).toMinutes();
        return BigDecimal.valueOf(minutesWorked)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private AttendanceResponse toResponse(AttendanceLog attendanceLog) {
        return new AttendanceResponse(
                attendanceLog.getId(),
                attendanceLog.getWorker().getId(),
                attendanceLog.getWorker().getName(),
                attendanceLog.getSite().getId(),
                attendanceLog.getSite().getSiteName(),
                attendanceLog.getClockIn(),
                attendanceLog.getClockOut(),
                attendanceLog.getTotalHoursWorked(),
                attendanceLog.getOvertimeHours(),
                attendanceLog.getFlagged()
        );
    }
}
