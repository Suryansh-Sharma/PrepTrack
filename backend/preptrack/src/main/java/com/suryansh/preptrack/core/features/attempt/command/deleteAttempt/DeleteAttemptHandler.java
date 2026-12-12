package com.suryansh.preptrack.core.features.attempt.command.deleteAttempt;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class DeleteAttemptHandler {
    private static final Logger logger = LoggerFactory.getLogger(DeleteAttemptHandler.class);
    private final AttemptRepository attemptRepository;

    public DeleteAttemptHandler(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    public void handle(DeleteAttemptCommand command) {
        var attempt = attemptRepository.findById(command.attemptId())
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find attempt !!"));

        try {
            attemptRepository.delete(attempt);
            logger.info("Attempt {} is deleted", attempt.getId());
        } catch (Exception e) {
            logger.error("Unable to delete attempt {}", e.getMessage());
            throw e;
        }
    }
}
