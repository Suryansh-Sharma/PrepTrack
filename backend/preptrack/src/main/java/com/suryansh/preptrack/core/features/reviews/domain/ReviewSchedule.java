package com.suryansh.preptrack.core.features.reviews.domain;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.auth.domain.AppUser;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class ReviewSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate nextReviewDate;

    private Integer intervalDays;

    private Integer repetition = 0;

    @Column(
            name = "ease_factor",
            precision = 5,
            scale = 2,
            nullable = false
    )
    private BigDecimal easeFactor = new BigDecimal("2.50");

    private Boolean lapsed = false;

    private Instant completedAt;

    private Instant lastReviewedAt;

    private Instant createdAt;

    private Instant updatedAt;

    // Foreign Key Table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_attempt_id")
    private Attempt lastAttempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private CatalogProblem problem;
}
