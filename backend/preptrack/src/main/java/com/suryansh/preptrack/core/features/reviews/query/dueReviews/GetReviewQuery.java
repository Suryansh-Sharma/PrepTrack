package com.suryansh.preptrack.core.features.reviews.query.dueReviews;

import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.PageableQuery;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;

public record GetReviewQuery(String sortBy,
                             SortDirectionRequest sortDirection,
                             PageRequest pageRequest) implements PageableQuery {

}
