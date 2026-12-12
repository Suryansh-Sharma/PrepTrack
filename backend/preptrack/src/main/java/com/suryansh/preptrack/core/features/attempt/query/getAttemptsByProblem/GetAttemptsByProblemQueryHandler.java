package com.suryansh.preptrack.core.features.attempt.query.getAttemptsByProblem;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.attempt.query.dto.AttemptResponse;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetAttemptsByProblemQueryHandler {
    private final AttemptRepository attemptRepository;

    public GetAttemptsByProblemQueryHandler(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    public PageResponse<AttemptResponse> handle(GetAttemptsByProblemQuery query) {
        Pageable pageable = query.toPageable();
        Page<Attempt> attemptPage = attemptRepository.findByProblem_Id(query.problemId(), pageable);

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
