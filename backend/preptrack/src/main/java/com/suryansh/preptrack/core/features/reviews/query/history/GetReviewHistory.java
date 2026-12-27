package com.suryansh.preptrack.core.features.reviews.query.history;

import com.suryansh.preptrack.core.features.reviews.domain.repository.ReviewHistoryRepository;
import com.suryansh.preptrack.core.features.reviews.query.dto.ReviewHistoryResponseDto;
import com.suryansh.preptrack.core.security.CurrentUserService;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetReviewHistory {
    private final ReviewHistoryRepository reviewHistoryRepository;
    private final CurrentUserService currentUserService;

    public PageResponse<ReviewHistoryResponseDto> handle(int page, int size) {
        Integer userId = currentUserService.getUserId();
        PageRequest pageable = PageRequest.of(page, size);

        Page<ReviewHistoryResponseDto> historyPage =
                reviewHistoryRepository.findHistoryByUserId(userId, pageable);

        return new PageResponse<>(
                historyPage.getContent(),
                historyPage.getNumber(),
                historyPage.getSize(),
                historyPage.getTotalElements(),
                historyPage.getTotalPages(),
                historyPage.isFirst(),
                historyPage.isLast()
        );
    }
}
