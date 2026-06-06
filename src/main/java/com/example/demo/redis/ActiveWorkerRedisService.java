package com.example.demo.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class ActiveWorkerRedisService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ActiveWorkerRedisService.class);
    private static final String ACTIVE_WORKER_KEY_PREFIX = "attendance:active:";
    private static final Duration ACTIVE_WORKER_TTL = Duration.ofHours(16);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void storeActiveWorker(ActiveWorkerResponse activeWorker) {
        try {
            redisTemplate.opsForValue().set(
                    buildKey(activeWorker.getWorkerId()),
                    objectMapper.writeValueAsString(activeWorker),
                    ACTIVE_WORKER_TTL
            );
        } catch (JsonProcessingException exception) {
            LOGGER.warn("Could not serialize active worker {}", activeWorker.getWorkerId(), exception);
        } catch (RuntimeException exception) {
            LOGGER.warn("Redis unavailable while storing active worker {}", activeWorker.getWorkerId(), exception);
        }
    }

    public List<ActiveWorkerResponse> getActiveWorkers() {
        try {
            Set<String> keys = redisTemplate.keys(ACTIVE_WORKER_KEY_PREFIX + "*");
            if (keys == null || keys.isEmpty()) {
                return Collections.emptyList();
            }

            List<String> values = redisTemplate.opsForValue().multiGet(keys);
            if (values == null) {
                return Collections.emptyList();
            }

            return values.stream()
                    .filter(value -> value != null && !value.trim().isEmpty())
                    .map(this::deserializeActiveWorker)
                    .filter(activeWorker -> activeWorker != null)
                    .collect(Collectors.toList());
        } catch (RuntimeException exception) {
            LOGGER.warn("Redis unavailable while reading active workers", exception);
            return Collections.emptyList();
        }
    }

    public void removeActiveWorker(Long workerId) {
        try {
            redisTemplate.delete(buildKey(workerId));
        } catch (RuntimeException exception) {
            LOGGER.warn("Redis unavailable while removing active worker {}", workerId, exception);
        }
    }

    private ActiveWorkerResponse deserializeActiveWorker(String value) {
        try {
            return objectMapper.readValue(value, ActiveWorkerResponse.class);
        } catch (JsonProcessingException exception) {
            LOGGER.warn("Could not deserialize active worker cache entry", exception);
            return null;
        }
    }

    private String buildKey(Long workerId) {
        return ACTIVE_WORKER_KEY_PREFIX + workerId;
    }
}
