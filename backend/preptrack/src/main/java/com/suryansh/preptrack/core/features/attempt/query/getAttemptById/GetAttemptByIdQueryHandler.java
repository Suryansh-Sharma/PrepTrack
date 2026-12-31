package com.suryansh.preptrack.core.features.attempt.query.getAttemptById;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.attempt.query.dto.AttemptResponse;
import com.suryansh.preptrack.core.security.CurrentUserService;
import org.springframework.stereotype.Service;

@Service
public class GetAttemptByIdQueryHandler {
    private final AttemptRepository attemptRepository;
    private final CurrentUserService currentUserService;
    public GetAttemptByIdQueryHandler(AttemptRepository attemptRepository, CurrentUserService currentUserService) {
        this.attemptRepository = attemptRepository;
        this.currentUserService = currentUserService;
    }

    public AttemptResponse handle(Integer id) {
        var userId = currentUserService.getUserId();
        return attemptRepository.findByIdAndUserId(id,userId)
                .map(AttemptResponse::fromEntity)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Unable to find attempt with id: " + id
                        )
                );
    }
}
