package com.suryansh.preptrack.core.features.problems.query.getAllProblem;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;

import java.time.Instant;

public record ProblemResponse(
        Integer id,
        String title,
        String topic,
        CatalogProblem.Difficulty difficulty,
        String externalLink,
        Instant createdAt,
        Instant updatedAt,
        String source,
        String externalProblemId,
        CreatedBy createdBy
) {
    public record CreatedBy(Integer id,
                            String displayName){}

    public static ProblemResponse fromEntity(CatalogProblem problem) {
        CreatedBy createdBy = null;

        var user = problem.getCreatedBy();

        if (user != null) {
            createdBy = new CreatedBy(
                    user.getId(),
                    user.getDisplayName()
            );
        }

        return new ProblemResponse(
                problem.getId(),
                problem.getTitle(),
                problem.getTopic(),
                problem.getDifficulty(),
                problem.getExternalLink(),
                problem.getCreatedAt(),
                problem.getUpdatedAt(),
                problem.getSource(),
                problem.getExternalProblemId(),
                createdBy
        );
    }
}