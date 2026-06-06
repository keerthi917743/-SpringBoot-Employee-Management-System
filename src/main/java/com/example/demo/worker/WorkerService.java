package com.example.demo.worker;

import com.example.demo.exception.ConflictApiException;
import com.example.demo.exception.NotFoundApiException;
import com.example.demo.redis.ActiveWorkerRedisService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class WorkerService {

    private final WorkerRepository workerRepository;
    private final ActiveWorkerRedisService activeWorkerRedisService;

    public List<WorkerResponse> getWorkers() {
        return workerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public WorkerResponse createWorker(WorkerRequest request) {
        if (workerRepository.existsByPhone(request.getPhone())) {
            throw new ConflictApiException(
                    "WORKER_PHONE_EXISTS",
                    "Worker phone already exists"
            );
        }

        Worker worker = new Worker(
                request.getName(),
                request.getPhone(),
                request.getDesignation(),
                request.getDailyWageRate(),
                request.getActive() == null || request.getActive()
        );

        return toResponse(workerRepository.save(worker));
    }

    public WorkerResponse updateWorker(Long workerId, WorkerRequest request) {
        Worker worker = workerRepository.findById(workerId)
                .orElseThrow(() -> new NotFoundApiException(
                        "WORKER_NOT_FOUND",
                        "Worker with id " + workerId + " does not exist"
                ));

        if (!worker.getPhone().equals(request.getPhone())
                && workerRepository.existsByPhone(request.getPhone())) {
            throw new ConflictApiException(
                    "WORKER_PHONE_EXISTS",
                    "Worker phone already exists"
            );
        }

        worker.setName(request.getName());
        worker.setPhone(request.getPhone());
        worker.setDesignation(request.getDesignation());
        worker.setDailyWageRate(request.getDailyWageRate());
        if (request.getActive() != null) {
            worker.setActive(request.getActive());
        }

        Worker savedWorker = workerRepository.save(worker);
        activeWorkerRedisService.removeActiveWorker(workerId);
        return toResponse(savedWorker);
    }

    private WorkerResponse toResponse(Worker worker) {
        return new WorkerResponse(
                worker.getId(),
                worker.getName(),
                worker.getPhone(),
                worker.getDesignation(),
                worker.getDailyWageRate(),
                worker.getActive()
        );
    }
}
