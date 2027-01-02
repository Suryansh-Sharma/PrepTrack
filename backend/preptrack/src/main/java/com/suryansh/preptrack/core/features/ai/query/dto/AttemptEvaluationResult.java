package com.suryansh.preptrack.core.features.ai.query.dto;

import java.util.List;

public record AttemptEvaluationResult(
        String summary,
        String timeComplexity,
        String spaceComplexity,
        List<String> bugsOrEdgeCases,
        List<String> suggestions,
        Integer score
) {
}
