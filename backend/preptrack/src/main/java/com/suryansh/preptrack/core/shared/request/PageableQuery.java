package com.suryansh.preptrack.core.shared.request;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public interface PageableQuery {
    String sortBy();
    SortDirectionRequest sortDirection();
    PageRequest pageRequest();

    default Pageable toPageable() {
        Sort.Direction direction = sortDirection() == SortDirectionRequest.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sort = sortBy() != null && !sortBy().isEmpty() ? sortBy() : "createdAt";

        int page = pageRequest() != null ? pageRequest().number() : 0;
        int size = pageRequest() != null ? pageRequest().size() : 10;

        return org.springframework.data.domain.PageRequest.of(page, size, Sort.by(direction, sort));
    }
}
