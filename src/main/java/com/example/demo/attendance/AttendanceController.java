package com.example.demo.attendance;

import com.example.demo.redis.ActiveWorkerResponse;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "api/attendance")
@AllArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping(path = "clock-in")
    public AttendanceResponse clockIn(@Valid @RequestBody ClockInRequest request) {
        return attendanceService.clockIn(request);
    }

    @PostMapping(path = "clock-out")
    public AttendanceResponse clockOut(@Valid @RequestBody ClockOutRequest request) {
        return attendanceService.clockOut(request);
    }

    @GetMapping(path = "active")
    public List<ActiveWorkerResponse> getActiveWorkers() {
        return attendanceService.getActiveWorkers();
    }

    @GetMapping(path = "log")
    public AttendanceLogPageResponse getLogs(
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return attendanceService.getLogs(workerId, from, to, page, size);
    }
}
