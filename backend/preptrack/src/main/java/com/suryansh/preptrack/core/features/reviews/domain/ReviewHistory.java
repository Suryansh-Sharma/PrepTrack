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

@Entity
@Table(name = "review_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private CatalogProblem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempt_id", nullable = false)
    private Attempt attempt;

    private Instant reviewedAt;

    private Integer previousIntervalDays;

    private Integer newIntervalDays;

    @Column(name = "previous_ease_factor", precision = 5, scale = 2)
    private BigDecimal previousEaseFactor;

    @Column(name = "new_ease_factor", nullable = false, precision = 5, scale = 2)
    private BigDecimal newEaseFactor;

    private Boolean lapsed;

    private Instant createdAt = Instant.now();
}
