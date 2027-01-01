package com.suryansh.preptrack.core.features.ai.service;

import com.suryansh.preptrack.core.features.ai.query.dto.AttemptEvaluationResult;
import com.suryansh.preptrack.core.features.attempt.domain.Attempt;

public interface AttemptEvaluator {
    EvaluationOutput evaluate(
            Attempt attempt,
            String baseUrl,
            String apiKey,
            String model
    );

    record EvaluationOutput(
            AttemptEvaluationResult result,
            Integer tokensUsed,
            long latencyMs
    ) {
    }
}
