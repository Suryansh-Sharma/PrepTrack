package com.suryansh.preptrack.core.features.reviews.domain.repository;

import com.suryansh.preptrack.core.features.auth.domain.AppUser;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReviewScheduleRepository extends JpaRepository<ReviewSchedule,Integer> {
    Page<ReviewSchedule> findByUserAndNextReviewDateLessThanEqualAndCompletedAtIsNull(AppUser user, LocalDate now, Pageable pageable);

    Page<ReviewSchedule> findByUserAndNextReviewDateGreaterThanAndCompletedAtIsNull(AppUser user, LocalDate now, Pageable pageable);

    Optional<ReviewSchedule> findByUserIdAndProblemId(Integer id, Integer problemId);

    // Dashboard methods
    @Query("SELECT COUNT(r) FROM ReviewSchedule r WHERE r.user.id = :userId AND r.nextReviewDate <= CURRENT_DATE AND r.completedAt IS NULL")
    long countDueReviews(Integer userId);
    @Query("SELECT COUNT(r) FROM ReviewSchedule r WHERE r.user.id = :userId AND r.lastReviewedAt >= :startOfDay")
    long countCompletedReviewsToday(Integer userId, Instant startOfDay);

    @Query("SELECT r.problem.topic, AVG(r.easeFactor) FROM ReviewSchedule r WHERE r.user.id = :userId GROUP BY r.problem.topic ORDER BY AVG(r.easeFactor) ASC")
    List<Object[]> findWeakestTopics(Integer userId, Pageable pageable);
}
