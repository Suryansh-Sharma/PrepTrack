package com.suryansh.preptrack.core.features.reviews.command.skipReview;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewResponseDto;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class SkipReviewHandler {
    private final CurrentUserService currentUserService;
    private final ReviewScheduleRepository reviewScheduleRepository;

    public ReviewResponseDto handle(Integer problemId) {
        var user = currentUserService.getUser();

        ReviewSchedule schedule = reviewScheduleRepository.findByUserIdAndProblemId(user.getId(), problemId)
                .orElseThrow(() -> new ResourceNotFoundException("No review schedule found for this problem to skip."));

        // Push the review target date out by 1 day
        schedule.setNextReviewDate(schedule.getNextReviewDate().plusDays(1));

        schedule = reviewScheduleRepository.save(schedule);

        return ReviewResponseDto.toResponse(schedule);
    }
}
