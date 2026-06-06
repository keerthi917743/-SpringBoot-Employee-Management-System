package com.example.demo.attendance;

import com.example.demo.site.Site;
import com.example.demo.worker.Worker;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@ToString(exclude = {"worker", "site"})
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "attendance_logs",
        indexes = {
                @Index(name = "idx_attendance_worker_clock_out", columnList = "worker_id, clock_out"),
                @Index(name = "idx_attendance_site_clock_in", columnList = "site_id, clock_in"),
                @Index(name = "idx_attendance_clock_in", columnList = "clock_in")
        }
)
public class AttendanceLog {

    @Id
    @EqualsAndHashCode.Include
    @SequenceGenerator(
            name = "attendance_log_sequence",
            sequenceName = "attendance_log_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            generator = "attendance_log_sequence",
            strategy = GenerationType.SEQUENCE
    )
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "worker_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_attendance_worker")
    )
    private Worker worker;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "site_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_attendance_site")
    )
    private Site site;

    @NotNull
    @Column(name = "clock_in", nullable = false)
    private LocalDateTime clockIn;

    @Column(name = "clock_out")
    private LocalDateTime clockOut;

    @Column(name = "total_hours_worked", precision = 6, scale = 2)
    private BigDecimal totalHoursWorked = BigDecimal.ZERO;

    @Column(name = "overtime_hours", precision = 6, scale = 2)
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean flagged = false;
}
