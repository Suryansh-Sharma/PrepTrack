package com.suryansh.preptrack.core.features.dashboard.query.getDashboard;

import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardResponse;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class GetDashboardQuery {
    private final CurrentUserService currentUserService;
    private final CatalogProblemRepository catalogProblemRepository;
    private final AttemptRepository attemptRepository;
    private final ReviewScheduleRepository reviewScheduleRepository;

    public GetDashboardQuery(CurrentUserService currentUserService, CatalogProblemRepository catalogProblemRepository, AttemptRepository attemptRepository, ReviewScheduleRepository reviewScheduleRepository) {
        this.currentUserService = currentUserService;
        this.catalogProblemRepository = catalogProblemRepository;
        this.attemptRepository = attemptRepository;
        this.reviewScheduleRepository = reviewScheduleRepository;
    }

    public DashboardResponse handle() {
        var userId = currentUserService.getUserId();

        // 1. Get Start of Today for time-based queries
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();

        // 2. Overview Stats (Using your JPQL)
        long totalProblem = catalogProblemRepository.countTotalProblem();
        long userSolvedProblem = attemptRepository.getUserSolvedProblem(userId);
        long userAttemptedProblem = attemptRepository.getUserAttemptedProblem(userId);
        long totalAttempts = attemptRepository.getUserTotalAttempts(userId);

        // 3. Current Streak Calculation
        List<LocalDate> activityDates = attemptRepository.findActivityDates(userId).stream()
                .map(Date::toLocalDate)
                .toList();

        int currentStreak = 0;
        LocalDate today = LocalDate.now();
        if (activityDates.contains(today) || activityDates.contains(today.minusDays(1))) {
            LocalDate checkDate = activityDates.contains(today) ? today : today.minusDays(1);
            for (LocalDate date : activityDates) {
                if (date.equals(checkDate)) {
                    currentStreak++;
                    checkDate = checkDate.minusDays(1);
                } else if (date.isBefore(checkDate)) {
                    break;
                }
            }
        }

        // 4. Today Stats (Using new JPQL)
        long dueReviews = reviewScheduleRepository.countDueReviews(userId);
        long completedReviewsToday = reviewScheduleRepository.countCompletedReviewsToday(userId, startOfDay);
        long problemsSolvedToday = attemptRepository.getUserSolvedProblemsToday(userId, startOfDay);

        // 5. Weakest Topics
        var weakestTopicsRaw = reviewScheduleRepository.findWeakestTopics(userId, PageRequest.of(0, 3));
        List<DashboardResponse.WeakestTopic> weakestTopics = weakestTopicsRaw.stream().map(row ->
                new DashboardResponse.WeakestTopic(
                        (String) row[0],
                        ((Number) row[1]).doubleValue()
                )
        ).toList();

        // 6. Recent Activity
        var recentAttempts = attemptRepository.getRecentActivity(userId, PageRequest.of(0, 5));
        List<DashboardResponse.RecentActivity> recentActivityList = recentAttempts.stream().map(attempt ->
                new DashboardResponse.RecentActivity(
                        attempt.getApproachNotes() != null && attempt.getApproachNotes().equals("Flashcard Review") ? "REVIEW" : "ATTEMPT",
                        attempt.getProblem().getId(),
                        attempt.getProblem().getTitle(),
                        attempt.getProblem().getDifficulty().name(),
                        attempt.getProblem().getTopic(),
                        attempt.getResult().name(),
                        attempt.getAttemptedOn()
                )
        ).toList();

        return new DashboardResponse(
                new DashboardResponse.Overview(

                        (int) totalProblem,
                        (int) userSolvedProblem,
                        (int) userAttemptedProblem,
                        (int) totalAttempts,
                        currentStreak
                ),
                new DashboardResponse.Today(
                        (int) dueReviews,
                        (int) completedReviewsToday,
                        (int) problemsSolvedToday
                ),
                weakestTopics,
                recentActivityList
        );
    }
}
