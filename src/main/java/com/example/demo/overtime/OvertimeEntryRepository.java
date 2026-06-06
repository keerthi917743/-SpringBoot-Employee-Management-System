package com.example.demo.overtime;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OvertimeEntryRepository extends JpaRepository<OvertimeEntry, Long> {

    @Query("SELECT SUM(o.overtimeHours) " +
            "FROM OvertimeEntry o " +
            "WHERE o.worker.id = :workerId " +
            "AND o.date >= :from " +
            "AND o.date < :to")
    BigDecimal sumOvertimeHoursForMonth(
            @Param("workerId") Long workerId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @EntityGraph(attributePaths = {"worker", "attendance"})
    List<OvertimeEntry> findByWorkerIdAndDateGreaterThanEqualAndDateLessThanOrderByDateAsc(
            Long workerId,
            LocalDate from,
            LocalDate to
    );

    @EntityGraph(attributePaths = {"worker", "attendance"})
    List<OvertimeEntry> findByWorkerIdAndDateGreaterThanEqualAndDateLessThanAndSettlementStatusOrderByDateAsc(
            Long workerId,
            LocalDate from,
            LocalDate to,
            SettlementStatus settlementStatus
    );

    Boolean existsByWorkerIdAndDateGreaterThanEqualAndDateLessThanAndSettlementStatus(
            Long workerId,
            LocalDate from,
            LocalDate to,
            SettlementStatus settlementStatus
    );
}
