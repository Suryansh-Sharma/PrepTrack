package com.suryansh.preptrack.core.features.ai.query.dto;

import com.suryansh.preptrack.core.features.ai.domain.AiEvaluation;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public record AiEvaluationResponse(
        Integer id,
        Integer attemptId,
        String provider,
        String model,
        String summary,
        String timeComplexity,
        String spaceComplexity,
        List<String> bugsOrEdgeCases,
        List<String> suggestions,
        Integer score,
        Integer tokensUsed,
        Long latencyMs,
        boolean degraded,
        Instant createdAt
) {
    public static AiEvaluationResponse fromEntity(AiEvaluation entity) {
        return new AiEvaluationResponse(
                entity.getId(),
                entity.getAttempt().getId(),
                entity.getProvider(),
                entity.getModel(),
                entity.getSummary(),
                entity.getTimeComplexity(),
                entity.getSpaceComplexity(),
                splitLines(entity.getBugsOrEdgeCases()),
                splitLines(entity.getSuggestions()),
                entity.getScore(),
                entity.getTokensUsed(),
                entity.getLatencyMs(),
                entity.isDegraded(),
                entity.getCreatedAt()
        );
    }

    private static List<String> splitLines(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
