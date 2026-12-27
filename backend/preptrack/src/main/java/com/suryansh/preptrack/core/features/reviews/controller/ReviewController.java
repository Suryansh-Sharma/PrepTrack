package com.suryansh.preptrack.core.features.reviews.controller;

import com.suryansh.preptrack.core.features.reviews.command.completeReview.CompleteReviewCommand;
import com.suryansh.preptrack.core.features.reviews.command.completeReview.CompleteReviewHandler;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewHistoryResponseDto;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewResponseDto;
import com.suryansh.preptrack.core.features.reviews.query.dueReviews.GetDueReviews;
import com.suryansh.preptrack.core.features.reviews.query.dueReviews.GetReviewQuery;
import com.suryansh.preptrack.core.features.reviews.query.history.GetReviewHistory;
import com.suryansh.preptrack.core.features.reviews.query.review.GetProblemReview;
import com.suryansh.preptrack.core.features.reviews.query.upcomingReviews.GetUpcomingReviews;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.suryansh.preptrack.core.features.reviews.command.skipReview.SkipReviewHandler;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReviewController {
    private final GetDueReviews getDueReviews;
    private final GetUpcomingReviews getUpcomingReviews;
    private final GetProblemReview getProblemReview;
    private final CompleteReviewHandler completeReviewHandler;
    private final SkipReviewHandler skipReviewHandler;
    private final GetReviewHistory getReviewHistory;

    @GetMapping("/me/reviews/due")
    public PageResponse<ReviewResponseDto> getDueReviews(@RequestParam(required = false, defaultValue = "nextReviewDate") String sortBy, @RequestParam(required = false, defaultValue = "ASC") SortDirectionRequest sortDirection,
                                                         @RequestParam(required = false, defaultValue = "0") int page, @RequestParam(required = false, defaultValue = "10") int size) {
        var pageRequest = new PageRequest(size, page);
        var query = new GetReviewQuery(sortBy, sortDirection, pageRequest);
        return getDueReviews.handle(query);
    }

    @GetMapping("/me/reviews/upcoming")
    public PageResponse<ReviewResponseDto> getUpcomingReviews(@RequestParam(required = false, defaultValue = "nextReviewDate") String sortBy, @RequestParam(required = false, defaultValue = "ASC") SortDirectionRequest sortDirection,
                                                              @RequestParam(required = false, defaultValue = "0") int page, @RequestParam(required = false, defaultValue = "10") int size) {
        var pageRequest = new PageRequest(size, page);
        var query = new GetReviewQuery(sortBy, sortDirection, pageRequest);
        return getUpcomingReviews.handle(query);
    }

    @GetMapping("/me/reviews/history")
    public PageResponse<ReviewHistoryResponseDto> getReviewHistory(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        return getReviewHistory.handle(page, size);
    }

    @GetMapping("/me/problems/{problemId}/review")
    public ReviewResponseDto getProblemReview(
            @PathVariable Integer problemId
    ) {
        return getProblemReview.handle(problemId);
    }

    @PostMapping("/problems/{problemId}/review")
    public ReviewResponseDto completeReview(
            @PathVariable Integer problemId,
            @RequestBody @Valid CompleteReviewCommand command
    ) {
        return completeReviewHandler.handle(problemId, command);
    }

    @PostMapping("/problems/{problemId}/review/skip")
    public ReviewResponseDto skipReview(
            @PathVariable Integer problemId
    ) {
        return skipReviewHandler.handle(problemId);
    }
}
