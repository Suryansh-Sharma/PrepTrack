package com.suryansh.preptrack.core.features.ai.command.upsertAiConfig;

import com.suryansh.preptrack.core.features.ai.domain.UserAiConfig;
import com.suryansh.preptrack.core.features.ai.domain.repository.UserAiConfigRepository;
import com.suryansh.preptrack.core.features.ai.query.dto.AiConfigResponse;
import com.suryansh.preptrack.core.features.ai.security.AesGcmCryptoService;
import com.suryansh.preptrack.core.features.ai.security.AiCryptoProvider;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
public class UpsertAiConfigHandler {
    private final UserAiConfigRepository userAiConfigRepository;
    private final CurrentUserService currentUserService;
    private final AiCryptoProvider aiCryptoProvider;

    public AiConfigResponse handle(UpsertAiConfigCommand command) {
        var user = currentUserService.getUser();
        AesGcmCryptoService crypto = aiCryptoProvider.require();
        Instant now = Instant.now();

        UserAiConfig config = userAiConfigRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserAiConfig created = new UserAiConfig();
                    created.setUser(user);
                    created.setCreatedAt(now);
                    return created;
                });

        config.setProvider(command.provider().trim());
        config.setBaseUrl(command.baseUrl().trim());
        config.setModel(command.model().trim());
        config.setEncryptedApiKey(crypto.encrypt(command.apiKey().trim()));
        config.setKeyHint(AesGcmCryptoService.maskKey(command.apiKey().trim()));
        config.setUpdatedAt(now);

        UserAiConfig saved = userAiConfigRepository.save(config);
        return AiConfigResponse.fromEntity(saved);
    }
}
