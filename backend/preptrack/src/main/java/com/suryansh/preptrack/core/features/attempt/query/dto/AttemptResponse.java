package com.suryansh.preptrack.core.features.attempt.query.dto;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;

import java.time.Instant;

public record AttemptResponse(
        Integer id,
        Integer problemId,
        Instant attemptedOn,
        Integer timeTakenMinutes,
        Integer confidence,
        String assistanceLevel,
        Attempt.RESULT result,
        String approachNotes,
        String solutionCode,
        String language,
        Instant createdAt
) {
    public static AttemptResponse fromEntity(Attempt attempt){
        return new AttemptResponse(
                attempt.getId(),
                attempt.getProblem().getId(),
                attempt.getAttemptedOn(),
                attempt.getTimeTakenMinutes(),
                attempt.getConfidence(),
                attempt.getAssistanceLevel(),
                attempt.getResult(),
                attempt.getApproachNotes(),
                attempt.getSolutionCode(),
                attempt.getLanguage(),
                attempt.getCreatedAt()
        );
    }
}