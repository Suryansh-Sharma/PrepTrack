package com.suryansh.preptrack.core.features.reviews.domain.repository;

import com.suryansh.preptrack.core.features.reviews.domain.ReviewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ReviewHistoryRepository extends JpaRepository<ReviewHistory, Integer> {
    long countByUserIdAndCreatedAtGreaterThanEqual(Integer userId, Instant startOfDay);

    List<ReviewHistory> findByUserIdAndCreatedAtGreaterThanEqual(Integer userId, Instant startDate);
}
