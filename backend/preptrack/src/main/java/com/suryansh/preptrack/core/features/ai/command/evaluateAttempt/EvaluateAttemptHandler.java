package com.suryansh.preptrack.core.features.ai.command.evaluateAttempt;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.ai.domain.AiEvaluation;
import com.suryansh.preptrack.core.features.ai.domain.UserAiConfig;
import com.suryansh.preptrack.core.features.ai.domain.repository.AiEvaluationRepository;
import com.suryansh.preptrack.core.features.ai.domain.repository.UserAiConfigRepository;
import com.suryansh.preptrack.core.features.ai.query.dto.AiEvaluationResponse;
import com.suryansh.preptrack.core.features.ai.security.AiCryptoProvider;
import com.suryansh.preptrack.core.features.ai.service.AttemptEvaluator;
import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluateAttemptHandler {
    private static final Logger log = LoggerFactory.getLogger(EvaluateAttemptHandler.class);

    private final CurrentUserService currentUserService;
    private final AttemptRepository attemptRepository;
    private final UserAiConfigRepository userAiConfigRepository;
    private final AiEvaluationRepository aiEvaluationRepository;
    private final AiCryptoProvider aiCryptoProvider;
    private final AttemptEvaluator attemptEvaluator;

    @Transactional
    public AiEvaluationResponse handle(Integer attemptId) {
        var user = currentUserService.getUser();
        Attempt attempt = attemptRepository.findByIdAndUserId(attemptId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Attempt not found"));

        UserAiConfig config = userAiConfigRepository.findByUserId(user.getId())
                .orElse(null);

        if (config == null) {
            return saveDegraded(attempt, "none", "none",
                    "No AI provider configured yet. Add your API key in AI Settings to enable code reviews.");
        }

        try {
            String apiKey = aiCryptoProvider.require().decrypt(config.getEncryptedApiKey());
            AttemptEvaluator.EvaluationOutput output = attemptEvaluator.evaluate(
                    attempt,
                    config.getBaseUrl(),
                    apiKey,
                    config.getModel()
            );

            AiEvaluation evaluation = new AiEvaluation();
            evaluation.setUser(user);
            evaluation.setAttempt(attempt);
            evaluation.setProvider(config.getProvider());
            evaluation.setModel(config.getModel());
            evaluation.setSummary(output.result().summary());
            evaluation.setTimeComplexity(output.result().timeComplexity());
            evaluation.setSpaceComplexity(output.result().spaceComplexity());
            evaluation.setBugsOrEdgeCases(joinLines(output.result().bugsOrEdgeCases()));
            evaluation.setSuggestions(joinLines(output.result().suggestions()));
            evaluation.setScore(clampScore(output.result().score()));
            evaluation.setTokensUsed(output.tokensUsed());
            evaluation.setLatencyMs(output.latencyMs());
            evaluation.setDegraded(false);
            evaluation.setCreatedAt(Instant.now());

            return AiEvaluationResponse.fromEntity(aiEvaluationRepository.save(evaluation));
        } catch (Exception e) {
            log.warn("AI evaluation degraded for attemptId={}, provider={}, reason={}",
                    attemptId, config.getProvider(), e.getMessage());
            return saveDegraded(attempt, config.getProvider(), config.getModel(),
                    "AI evaluation is temporarily unavailable. Your attempt data is safely saved.");
        }
    }

    private AiEvaluationResponse saveDegraded(Attempt attempt, String provider, String model, String message) {
        AiEvaluation evaluation = new AiEvaluation();
        evaluation.setUser(attempt.getUser());
        evaluation.setAttempt(attempt);
        evaluation.setProvider(provider);
        evaluation.setModel(model);
        evaluation.setSummary(message);
        evaluation.setDegraded(true);
        evaluation.setCreatedAt(Instant.now());
        return AiEvaluationResponse.fromEntity(aiEvaluationRepository.save(evaluation));
    }

    private static String joinLines(List<String> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        return String.join("\n", items);
    }

    private static Integer clampScore(Integer score) {
        if (score == null) {
            return null;
        }
        return Math.max(1, Math.min(10, score));
    }
}
