package com.suryansh.preptrack.core.features.ai.command.deleteAiConfig;

import com.suryansh.preptrack.core.features.ai.domain.repository.UserAiConfigRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class DeleteAiConfigHandler {
    private final UserAiConfigRepository userAiConfigRepository;
    private final CurrentUserService currentUserService;

    public void handle() {
        Integer userId = currentUserService.getUserId();
        userAiConfigRepository.deleteByUserId(userId);
    }
}
