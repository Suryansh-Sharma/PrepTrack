package com.suryansh.preptrack.core.features.ai.query.getEvaluations;

import com.suryansh.preptrack.core.features.ai.domain.repository.AiEvaluationRepository;
import com.suryansh.preptrack.core.features.ai.query.dto.AiEvaluationResponse;
import com.suryansh.preptrack.core.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAttemptEvaluationsHandler {
    private final AiEvaluationRepository aiEvaluationRepository;
    private final CurrentUserService currentUserService;

    public List<AiEvaluationResponse> handle(Integer attemptId) {
        Integer userId = currentUserService.getUserId();
        return aiEvaluationRepository.findByAttemptIdAndUserId(attemptId, userId).stream()
                .map(AiEvaluationResponse::fromEntity)
                .toList();
    }
}
