package com.example.demo.attendance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {

    Boolean existsByWorkerIdAndClockOutIsNull(Long workerId);

    Optional<AttendanceLog> findFirstByWorkerIdAndClockOutIsNullOrderByClockInDesc(Long workerId);

    @EntityGraph(attributePaths = {"worker", "site"})
    @Query(
            value = "SELECT a FROM AttendanceLog a " +
                    "WHERE (:workerId IS NULL OR a.worker.id = :workerId) " +
                    "AND a.clockIn >= :from " +
                    "AND a.clockIn <= :to " +
                    "ORDER BY a.clockIn DESC",
            countQuery = "SELECT COUNT(a) FROM AttendanceLog a " +
                    "WHERE (:workerId IS NULL OR a.worker.id = :workerId) " +
                    "AND a.clockIn >= :from " +
                    "AND a.clockIn <= :to"
    )
    Page<AttendanceLog> searchLogs(
            @Param("workerId") Long workerId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
}
