package com.suryansh.preptrack.core.features.attempt.query.getAttemptsByProblem;

import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.suryansh.preptrack.core.shared.request.PageableQuery;

public record GetAttemptsByProblemQuery(
        Integer problemId,
        String sortBy,
        SortDirectionRequest sortDirection,
        PageRequest pageRequest
) implements PageableQuery {
}
