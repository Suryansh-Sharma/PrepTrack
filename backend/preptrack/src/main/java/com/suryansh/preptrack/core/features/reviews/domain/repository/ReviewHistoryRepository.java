package com.suryansh.preptrack.core.features.reviews.domain.repository;

import com.suryansh.preptrack.core.features.reviews.domain.ReviewHistory;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewHistoryResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ReviewHistoryRepository extends JpaRepository<ReviewHistory, Integer> {
    @Query("""
                SELECT new com.suryansh.preptrack.core.features.reviews.query.dto.ReviewHistoryResponseDto(
                    rh.id,
                    rh.problem.id,
                    rh.problem.title,
                    rh.reviewedAt,
                    rh.newIntervalDays,
                    CAST(NULL AS integer),
                    rh.newEaseFactor,
                    rh.lapsed
                )
                FROM ReviewHistory rh
                WHERE rh.user.id = :userId
                ORDER BY rh.reviewedAt DESC
            """)
    Page<ReviewHistoryResponseDto> findHistoryByUserId(@Param("userId") Integer userId, Pageable pageable);
    List<ReviewHistory> findByUserIdAndCreatedAtGreaterThanEqual(Integer userId, Instant startDate);
}
