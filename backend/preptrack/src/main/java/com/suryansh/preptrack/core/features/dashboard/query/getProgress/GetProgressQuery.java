package com.suryansh.preptrack.core.features.dashboard.query.getProgress;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardProgressResponse;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewHistory;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewHistoryRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GetProgressQuery {
    private final CurrentUserService currentUserService;
    private final AttemptRepository attemptRepository;
    private final ReviewHistoryRepository reviewHistoryRepository;

    public GetProgressQuery(CurrentUserService currentUserService, AttemptRepository attemptRepository, ReviewHistoryRepository reviewHistoryRepository) {
        this.currentUserService = currentUserService;
        this.attemptRepository = attemptRepository;
        this.reviewHistoryRepository = reviewHistoryRepository;
    }

    public DashboardProgressResponse handle(DashboardProgressResponse.ProgressPeriod period) {
        Integer userId = currentUserService.getUserId();
        LocalDate today = LocalDate.now();
        LocalDate startDate;

        switch (period) {
            case SEVEN_DAYS -> startDate = today.minusDays(7);
            case THIRTY_DAYS -> startDate = today.minusDays(30);
            case NINETY_DAYS -> startDate = today.minusDays(90);
            case ONE_YEAR -> startDate = today.minusDays(365);
            default -> throw new IllegalArgumentException("Unknown progress period: " + period);
        }

        Instant startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<Attempt> attempts = attemptRepository.findByUserIdAndAttemptedOnGreaterThanEqual(userId, startInstant);
        List<ReviewHistory> reviews = reviewHistoryRepository.findByUserIdAndCreatedAtGreaterThanEqual(userId, startInstant);

        Map<LocalDate, DashboardProgressResponse.ProgressData> map = new HashMap<>();
        
        // Pre-fill map to ensure there are no gaps
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(today)) {
            map.put(currentDate, new DashboardProgressResponse.ProgressData(currentDate, 0, 0, 0));
            currentDate = currentDate.plusDays(1);
        }

        for (Attempt attempt : attempts) {
            LocalDate date = attempt.getAttemptedOn().atZone(ZoneId.systemDefault()).toLocalDate();
            if (map.containsKey(date)) {
                var existing = map.get(date);
                long newSolved = existing.solved() + (attempt.getResult() == Attempt.RESULT.SOLVED ? 1 : 0);
                map.put(date, new DashboardProgressResponse.ProgressData(date, newSolved, existing.attempts() + 1, existing.reviews()));
            }
        }

        for (ReviewHistory review : reviews) {
            LocalDate date = review.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate();
            if (map.containsKey(date)) {
                map.computeIfPresent(date, (k, existing) -> new DashboardProgressResponse.ProgressData(date, existing.solved(), existing.attempts(), existing.reviews() + 1));
            }
        }

        List<DashboardProgressResponse.ProgressData> dataList = map.values().stream()
                .sorted(Comparator.comparing(DashboardProgressResponse.ProgressData::date))
                .collect(Collectors.toList());

        return new DashboardProgressResponse(period, dataList);
    }
}
