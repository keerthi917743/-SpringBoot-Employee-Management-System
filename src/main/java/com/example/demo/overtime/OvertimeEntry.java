package com.example.demo.overtime;

import com.example.demo.attendance.AttendanceLog;
import com.example.demo.worker.Worker;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@ToString(exclude = {"worker", "attendance"})
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "overtime_entries",
        indexes = {
                @Index(name = "idx_overtime_worker_date", columnList = "worker_id, work_date"),
                @Index(name = "idx_overtime_settlement_status", columnList = "settlement_status"),
                @Index(name = "idx_overtime_attendance", columnList = "attendance_id")
        }
)
public class OvertimeEntry {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(
            name = "overtime_entry_sequence",
            sequenceName = "overtime_entry_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            generator = "overtime_entry_sequence",
            strategy = GenerationType.SEQUENCE
    )
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "worker_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_overtime_worker")
    )
    private Worker worker;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "attendance_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_overtime_attendance")
    )
    private AttendanceLog attendance;

    @NotNull
    @Column(name = "work_date", nullable = false)
    private LocalDate date;

    @NotNull
    @Column(name = "overtime_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal overtimeHours;

    @NotNull
    @Column(name = "overtime_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal overtimeRate;

    @NotNull
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_status", nullable = false, length = 20)
    private SettlementStatus settlementStatus = SettlementStatus.PENDING;
}
