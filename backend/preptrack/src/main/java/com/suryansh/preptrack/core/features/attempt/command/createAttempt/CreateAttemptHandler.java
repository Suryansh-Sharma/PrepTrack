package com.suryansh.preptrack.core.features.attempt.command.createAttempt;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.features.reviews.domain.ReviewSchedule;
import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewScheduleRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
public class CreateAttemptHandler {
    private final AttemptRepository attemptRepository;
    private final CurrentUserService currentUserService;
    private final CatalogProblemRepository catalogProblemRepository;
    private final ReviewScheduleRepository reviewScheduleRepository;

    public String handle(CreateAttemptCommand command) {
        var user = currentUserService.getUser();

        CatalogProblem catalogProblem = catalogProblemRepository.findById(command.problemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with Id: " + command.problemId()));

        Attempt attempt = Attempt.create(command, user, catalogProblem);
        attempt = attemptRepository.save(attempt);

        // Initialize Review Schedule if it doesn't exist (puts it into the system)
        ReviewSchedule schedule = reviewScheduleRepository.findByUserIdAndProblemId(user.getId(), catalogProblem.getId())
                .orElseGet(() -> {
                    ReviewSchedule newSchedule = new ReviewSchedule();
                    newSchedule.setUser(user);
                    newSchedule.setProblem(catalogProblem);
                    newSchedule.setRepetition(0);
                    newSchedule.setIntervalDays(1); // Baseline: review tomorrow
                    newSchedule.setEaseFactor(new BigDecimal("2.50"));
                    newSchedule.setLapsed(false);
                    newSchedule.setNextReviewDate(LocalDate.now().plusDays(1));
                    newSchedule.setCreatedAt(Instant.now());
                    newSchedule.setUpdatedAt(Instant.now());
                    return newSchedule;
                });

        // Set last attempt mapping
        schedule.setLastAttempt(attempt);
        reviewScheduleRepository.save(schedule);

        return "Attempt added successfully";
    }
}
