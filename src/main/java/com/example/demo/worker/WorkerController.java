package com.example.demo.worker;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping(path = "api/workers")
@AllArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @GetMapping
    public List<WorkerResponse> getWorkers() {
        return workerService.getWorkers();
    }

    @PostMapping
    public WorkerResponse createWorker(@Valid @RequestBody WorkerRequest request) {
        return workerService.createWorker(request);
    }

    @PutMapping(path = "{workerId}")
    public WorkerResponse updateWorker(
            @PathVariable("workerId") Long workerId,
            @Valid @RequestBody WorkerRequest request) {
        return workerService.updateWorker(workerId, request);
    }
}
