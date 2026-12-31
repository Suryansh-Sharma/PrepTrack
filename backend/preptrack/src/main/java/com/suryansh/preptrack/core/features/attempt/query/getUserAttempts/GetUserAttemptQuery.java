package com.suryansh.preptrack.core.features.attempt.query.getUserAttempts;

import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.PageableQuery;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;

public record GetUserAttemptQuery(
        String sortBy, 
        SortDirectionRequest sortDirection, 
        PageRequest pageRequest
) implements PageableQuery {
}
