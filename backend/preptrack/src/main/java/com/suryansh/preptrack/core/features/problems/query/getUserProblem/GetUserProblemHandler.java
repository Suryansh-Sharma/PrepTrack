package com.suryansh.preptrack.core.features.problems.query.getUserProblem;

import com.suryansh.preptrack.core.features.problems.domain.UserProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.UserProblemRepository;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.GetAllProblemQuery;
import com.suryansh.preptrack.core.security.CurrentUserService;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GetUserProblemHandler {
    private final CurrentUserService currentUserService;
    private final UserProblemRepository userProblemRepository;

    public GetUserProblemHandler(CurrentUserService currentUserService, UserProblemRepository userProblemRepository) {
        this.currentUserService = currentUserService;
        this.userProblemRepository = userProblemRepository;
    }

    public PageResponse<UserProblemResponse> handle(GetAllProblemQuery query) {
        Pageable pageable = query.toPageable();
        
        Integer userId = currentUserService.getUserId();
        
        Specification<UserProblem> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            predicates.add(cb.equal(root.get("user").get("id"), userId));

            if (cq != null && cq.getResultType() != Long.class && cq.getResultType() != long.class) {
                root.fetch("problem", JoinType.INNER).fetch("createdBy", JoinType.LEFT);
            }

            if (query.search() != null && !query.search().trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("problem").get("title")), "%" + query.search().toLowerCase() + "%"));
            }
            if (query.topic() != null && !query.topic().trim().isEmpty()) {
                predicates.add(cb.equal(root.get("problem").get("topic"), query.topic()));
            }
            if (query.difficulty() != null) {
                predicates.add(cb.equal(root.get("problem").get("difficulty"), query.difficulty()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<UserProblem> userProblems = userProblemRepository.findAll(spec, pageable);


        return new PageResponse<>(
                userProblems.getContent().stream().map(UserProblemResponse::fromEntity).toList(),
                userProblems.getNumber(),
                userProblems.getSize(),
                userProblems.getTotalElements(),
                userProblems.getTotalPages(),
                userProblems.isFirst(),
                userProblems.isLast()
        );
    }
}
