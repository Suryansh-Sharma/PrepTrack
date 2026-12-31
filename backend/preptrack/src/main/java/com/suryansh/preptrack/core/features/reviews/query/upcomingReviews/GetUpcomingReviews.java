package com.suryansh.preptrack.core.features.reviews.query.upcomingReviews;

import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewResponseDto;
import com.suryansh.preptrack.core.features.reviews.query.dueReviews.GetReviewQuery;
import com.suryansh.preptrack.core.security.CurrentUserService;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class GetUpcomingReviews {
    private final CurrentUserService currentUserService;
    private final ReviewScheduleRepository reviewScheduleRepository;

    public GetUpcomingReviews(CurrentUserService currentUserService, ReviewScheduleRepository reviewScheduleRepository) {
        this.currentUserService = currentUserService;
        this.reviewScheduleRepository = reviewScheduleRepository;
    }

    public PageResponse<ReviewResponseDto> handle(GetReviewQuery query) {
        var user = currentUserService.getUser();
        Pageable pageable = query.toPageable();

        Page<ReviewSchedule> page =
                reviewScheduleRepository
                        .findByUserAndNextReviewDateGreaterThanAndCompletedAtIsNull(user, LocalDate.now(),pageable);
        var response = page.stream().map(ReviewResponseDto::toResponse).toList();

        return new PageResponse<>(
                response,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
