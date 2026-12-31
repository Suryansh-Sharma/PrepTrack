package com.suryansh.preptrack.core.features.attempt.command.updateAttempt;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class UpdateAttemptHandler {
    private static final Logger logger = LoggerFactory.getLogger(UpdateAttemptHandler.class);
    private final AttemptRepository attemptRepository;
    private final CurrentUserService currentUserService;

    public UpdateAttemptHandler(AttemptRepository attemptRepository, CurrentUserService currentUserService) {
        this.attemptRepository = attemptRepository;
        this.currentUserService = currentUserService;
    }

    public void handle(UpdateAttemptCommand command) {
        Integer userId = currentUserService.getUserId();
        var attempt = attemptRepository.findByIdAndUserId(command.attemptId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Unable to find attempt !!"));

        attempt.updateDetails(command);

        try{
            attemptRepository.save(attempt);
            logger.info("Attempt {} is updated",attempt.getId());
        }catch (Exception e){
            logger.error("Unable to update attempt {}",e.getMessage());
            throw e;
        }
    }
}
