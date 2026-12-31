package com.suryansh.preptrack.core.features.dashboard.query.getActivityTimeline;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardActivityItem;
import com.suryansh.preptrack.core.security.CurrentUserService;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetActivityTimelineQuery {
    private final CurrentUserService currentUserService;
    private final AttemptRepository attemptRepository;

    public GetActivityTimelineQuery(CurrentUserService currentUserService, AttemptRepository attemptRepository) {
        this.currentUserService = currentUserService;
        this.attemptRepository = attemptRepository;
    }

    public PageResponse<DashboardActivityItem> handle(int page, int size) {
        Integer userId = currentUserService.getUserId();
        Page<Attempt> attempts = attemptRepository.findByUserIdOrderByAttemptedOnDesc(userId, PageRequest.of(page, size));

        List<DashboardActivityItem> items = attempts.getContent().stream().map(attempt -> {
            boolean isReview = "Flashcard Review".equals(attempt.getApproachNotes());
            String type = isReview ? "REVIEW" : "ATTEMPT";
            String result = null;
            String rating = null;

            if (isReview) {
                // Map integer confidence to text rating
                if (attempt.getConfidence() != null) {
                    rating = switch (attempt.getConfidence()) {
                        case 5 -> "EASY";
                        case 4 -> "GOOD";
                        case 3 -> "HARD";
                        default -> "AGAIN";
                    };
                } else {
                    rating = "GOOD"; // fallback
                }
            } else {
                result = attempt.getResult() != null ? attempt.getResult().name() : null;
            }

            return new DashboardActivityItem(
                    type,
                    attempt.getProblem().getId(),
                    attempt.getProblem().getTitle(),
                    result,
                    rating,
                    attempt.getAttemptedOn()
            );
        }).toList();

        return new PageResponse<>(
                items,
                attempts.getNumber(),
                attempts.getSize(),
                attempts.getTotalElements(),
                attempts.getTotalPages(),
                attempts.isFirst(),
                attempts.isLast()
        );
    }
}
