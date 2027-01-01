package com.suryansh.preptrack.core.features.ai.controller;

import com.suryansh.preptrack.core.features.ai.command.evaluateAttempt.EvaluateAttemptHandler;
import com.suryansh.preptrack.core.features.ai.query.dto.AiEvaluationResponse;
import com.suryansh.preptrack.core.features.ai.query.getEvaluations.GetAttemptEvaluationsHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attempts/{attemptId}")
@RequiredArgsConstructor
public class AiEvaluationController {
    private final EvaluateAttemptHandler evaluateAttemptHandler;
    private final GetAttemptEvaluationsHandler getAttemptEvaluationsHandler;

    @PostMapping("/evaluate")
    public AiEvaluationResponse evaluateAttempt(@PathVariable Integer attemptId) {
        return evaluateAttemptHandler.handle(attemptId);
    }

    @GetMapping("/evaluations")
    public List<AiEvaluationResponse> getAttemptEvaluations(@PathVariable Integer attemptId) {
        return getAttemptEvaluationsHandler.handle(attemptId);
    }
}
