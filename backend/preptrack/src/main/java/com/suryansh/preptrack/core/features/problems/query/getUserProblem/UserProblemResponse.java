package com.suryansh.preptrack.core.features.problems.query.getUserProblem;

import com.suryansh.preptrack.core.features.problems.domain.UserProblem;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.ProblemResponse;

import java.time.Instant;

public record UserProblemResponse(ProblemResponse problem, boolean isArchived, String personalNotes, Instant createdAt) {

    public static UserProblemResponse fromEntity(UserProblem userProblem){
        return new UserProblemResponse(
                ProblemResponse.fromEntity(userProblem.getProblem()),
                userProblem.isArchived(),
                userProblem.getPersonalNotes(),
                userProblem.getCreatedAt()
        );
    }
}
