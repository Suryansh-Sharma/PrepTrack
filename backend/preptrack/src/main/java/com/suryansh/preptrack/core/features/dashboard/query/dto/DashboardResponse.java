package com.suryansh.preptrack.core.features.dashboard.query.dto;

import java.time.Instant;
import java.util.List;

public record DashboardResponse(
        Overview overview,
        Today today,
        List<WeakestTopic> weakestTopics,
        List<RecentActivity> recentActivity
) {
    public record Overview(
            int totalProblems,
            int solvedProblems,
            int attemptedProblems,
            int totalAttempts,
            int currentStreak
    ) {}

    public record Today(
            int reviewsDue,
            int reviewsCompleted,
            int problemsSolved
    ) {}

    public record WeakestTopic(
            String topic,
            double averageEase
    ) {}

    public record RecentActivity(
            String type, // "ATTEMPT" or "REVIEW"
            Integer problemId,
            String problemTitle,
            String difficulty,
            String topic,
            String result, // "SOLVED", "FAILED" or "GOOD", "HARD" etc.
            Instant occurredAt
    ) {}
}
