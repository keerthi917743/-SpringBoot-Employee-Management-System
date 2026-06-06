package com.example.demo.overtime;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/overtime")
@AllArgsConstructor
public class OvertimeController {

    private final OvertimeService overtimeService;

    @GetMapping(path = "summary/{workerId}")
    public OvertimeSummaryResponse getSummary(
            @PathVariable("workerId") Long workerId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String month) {
        return overtimeService.getSummary(workerId, year, month);
    }

    @PostMapping(path = "settle/{workerId}")
    public SettlementResponse settleWorker(
            @PathVariable("workerId") Long workerId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String month) {
        return overtimeService.settleWorker(workerId, year, month);
    }
}
