package com.suryansh.preptrack.core.features.reviews.command.completeReview;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewHistory;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewHistoryRepository;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewResponseDto;
import com.suryansh.preptrack.core.features.reviews.util.SpacedRepetitionCalculator;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Service
@Transactional
public class CompleteReviewHandler {
    private final CurrentUserService currentUserService;
    private final CatalogProblemRepository catalogProblemRepository;
    private final ReviewScheduleRepository reviewScheduleRepository;
    private final AttemptRepository attemptRepository;
    private final ReviewHistoryRepository reviewHistoryRepository;

    public CompleteReviewHandler(CurrentUserService currentUserService, CatalogProblemRepository catalogProblemRepository, ReviewScheduleRepository reviewScheduleRepository, AttemptRepository attemptRepository, ReviewHistoryRepository reviewHistoryRepository) {
        this.currentUserService = currentUserService;
        this.catalogProblemRepository = catalogProblemRepository;
        this.reviewScheduleRepository = reviewScheduleRepository;
        this.attemptRepository = attemptRepository;
        this.reviewHistoryRepository = reviewHistoryRepository;
    }

    public ReviewResponseDto handle(Integer problemId, CompleteReviewCommand command) {
        var user = currentUserService.getUser();
        CatalogProblem problem = catalogProblemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find problem"));

        ReviewSchedule schedule = reviewScheduleRepository.findByUserIdAndProblemId(user.getId(), problem.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cannot review a problem that hasn't been attempted yet."));

        // Create a lightweight attempt for the flashcard review to satisfy constraints
        Attempt attempt = new Attempt();
        attempt.setUser(user);
        attempt.setProblem(problem);
        attempt.setAttemptedOn(Instant.now());
        attempt.setTimeTakenMinutes(0);
        attempt.setConfidence(command.confidence());
        attempt.setAssistanceLevel("Review");
        attempt.setResult(Attempt.RESULT.SOLVED);
        attempt.setApproachNotes("Flashcard Review");
        attempt.setSolutionCode("");
        attempt.setLanguage("None");
        attempt.setCreatedAt(Instant.now());
        
        attempt = attemptRepository.save(attempt);

        int previousInterval = schedule.getIntervalDays() != null ? schedule.getIntervalDays() : 0;
        BigDecimal previousEase = schedule.getEaseFactor();

        var sm2Result = SpacedRepetitionCalculator.calculateNextReview(
                command.confidence(),
                schedule.getRepetition() != null ? schedule.getRepetition() : 0,
                previousInterval,
                previousEase.doubleValue()
        );

        schedule.setRepetition(sm2Result.repetitions());
        schedule.setIntervalDays(sm2Result.interval());
        schedule.setEaseFactor(BigDecimal.valueOf(sm2Result.easeFactor()));
        schedule.setLapsed(sm2Result.lapsed());
        schedule.setLastAttempt(attempt);
        schedule.setLastReviewedAt(Instant.now());
        schedule.setNextReviewDate(LocalDate.now().plusDays(sm2Result.interval()));

        schedule = reviewScheduleRepository.save(schedule);

        ReviewHistory history = new ReviewHistory();
        history.setUser(user);
        history.setProblem(problem);
        history.setAttempt(attempt);
        history.setReviewedAt(Instant.now());
        history.setPreviousIntervalDays(previousInterval);
        history.setNewIntervalDays(sm2Result.interval());
        history.setPreviousEaseFactor(previousEase);
        history.setNewEaseFactor(BigDecimal.valueOf(sm2Result.easeFactor()));
        history.setLapsed(sm2Result.lapsed());
        history.setCreatedAt(Instant.now());
        
        reviewHistoryRepository.save(history);

        return ReviewResponseDto.toResponse(schedule);
    }
}
