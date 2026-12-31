package com.suryansh.preptrack.core.features.problems.query.getAllProblem;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class GetAllProblemQueryHandler {

    private final CatalogProblemRepository catalogProblemRepository;

    public PageResponse<ProblemResponse> handle(GetAllProblemQuery query) {
        Pageable pageable = query.toPageable();

        // 2. Build the Specification for filtering
        Specification<CatalogProblem> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Avoid N+1 Problem by fetch-joining 'createdBy'
            if (Objects.requireNonNull(cq).getResultType() != Long.class && cq.getResultType() != long.class) {
                root.fetch("createdBy", JoinType.LEFT);
            }

            if (query.search() != null && !query.search().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + query.search().toLowerCase() + "%"));
            }
            if (query.topic() != null && !query.topic().trim().isEmpty()) {
                predicates.add(cb.equal(root.get("topic"), query.topic()));
            }
            if (query.difficulty() != null) {
                predicates.add(cb.equal(root.get("difficulty"), query.difficulty()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 3. Fetch from DB
        Page<CatalogProblem> catalogProblemsPage = catalogProblemRepository.findAll(spec, pageable);

        // 4. Map to Response
        List<ProblemResponse> responses = catalogProblemsPage.getContent().stream()
                .map(ProblemResponse::fromEntity)
                .toList();

        // 5. Wrap in PageResponse
        return new PageResponse<>(
                responses,
                catalogProblemsPage.getNumber(),
                catalogProblemsPage.getSize(),
                catalogProblemsPage.getTotalElements(),
                catalogProblemsPage.getTotalPages(),
                catalogProblemsPage.isFirst(),
                catalogProblemsPage.isLast()
        );
    }
}
