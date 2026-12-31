package com.suryansh.preptrack.core.features.attempt.query.getAttemptsByProblem;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.attempt.query.dto.AttemptResponse;
import com.suryansh.preptrack.core.security.CurrentUserService;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetAttemptsByProblemQueryHandler {
    private final AttemptRepository attemptRepository;
    private final CurrentUserService currentUserService;

    public GetAttemptsByProblemQueryHandler(AttemptRepository attemptRepository, CurrentUserService currentUserService) {
        this.attemptRepository = attemptRepository;
        this.currentUserService = currentUserService;
    }

    public PageResponse<AttemptResponse> handle(GetAttemptsByProblemQuery query) {
        Integer userId = currentUserService.getUserId();
        Pageable pageable = query.toPageable();
        Page<Attempt> attemptPage = attemptRepository.findByProblemIdAndUserId(query.problemId(), userId, pageable);

        List<AttemptResponse> responses = attemptPage.getContent().stream()
                .map(AttemptResponse::fromEntity)
                .toList();

        return new PageResponse<>(
                responses,
                attemptPage.getNumber(),
                attemptPage.getSize(),
                attemptPage.getTotalElements(),
                attemptPage.getTotalPages(),
                attemptPage.isFirst(),
                attemptPage.isLast()
        );
    }
}
