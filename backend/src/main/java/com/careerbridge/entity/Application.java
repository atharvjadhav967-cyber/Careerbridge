package com.careerbridge.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.time.LocalDateTime;

/** One student applying to one job. The unique constraint prevents duplicate applications (race-condition safe). */
@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_job_student", columnNames = {"job_id", "student_id"}),
        indexes = {@Index(name = "idx_app_job", columnList = "job_id"),
                   @Index(name = "idx_app_student", columnList = "student_id")})
@Getter @Setter @NoArgsConstructor
public class Application {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id")
    private StudentProfile student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    private Instant appliedAt = Instant.now();

    // interview details (set when company schedules)
    private LocalDateTime interviewAt;
    private String interviewMode;
    private String interviewLink;
}
