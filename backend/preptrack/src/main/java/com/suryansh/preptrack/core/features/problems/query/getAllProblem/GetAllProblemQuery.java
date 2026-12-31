package com.suryansh.preptrack.core.features.problems.query.getAllProblem;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.suryansh.preptrack.core.shared.request.PageableQuery;

public record GetAllProblemQuery(
        String search,
        String topic,
        CatalogProblem.Difficulty difficulty,
        String sortBy,
        SortDirectionRequest sortDirection,
        PageRequest pageRequest
) implements PageableQuery {
}
