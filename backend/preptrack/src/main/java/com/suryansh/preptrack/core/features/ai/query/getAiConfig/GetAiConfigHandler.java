package com.suryansh.preptrack.core.features.ai.query.getAiConfig;

import com.suryansh.preptrack.core.features.ai.domain.repository.UserAiConfigRepository;
import com.suryansh.preptrack.core.features.ai.query.dto.AiConfigResponse;
import com.suryansh.preptrack.core.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAiConfigHandler {
    private final UserAiConfigRepository userAiConfigRepository;
    private final CurrentUserService currentUserService;

    public AiConfigResponse handle() {
        Integer userId = currentUserService.getUserId();
        return userAiConfigRepository.findByUserId(userId)
                .map(AiConfigResponse::fromEntity)
                .orElseGet(AiConfigResponse::notConfigured);
    }
}
