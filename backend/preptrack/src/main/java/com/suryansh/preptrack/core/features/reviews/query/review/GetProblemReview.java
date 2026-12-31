package com.suryansh.preptrack.core.features.reviews.query.review;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewResponseDto;
import com.suryansh.preptrack.core.security.CurrentUserService;
import org.springframework.stereotype.Service;

@Service
public class GetProblemReview {
    private final CurrentUserService currentUserService;
    private final ReviewScheduleRepository reviewScheduleRepository;

    public GetProblemReview(
            CurrentUserService currentUserService,
            ReviewScheduleRepository reviewScheduleRepository
    ) {
        this.currentUserService = currentUserService;
        this.reviewScheduleRepository = reviewScheduleRepository;
    }

    public ReviewResponseDto handle(Integer problemId) {

        var user = currentUserService.getUser();

        var reviewSchedule =
                reviewScheduleRepository
                        .findByUserIdAndProblemId(user.getId(), problemId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Review schedule not found for problem: " + problemId
                        ));

        return ReviewResponseDto.toResponse(reviewSchedule);
    }
}
