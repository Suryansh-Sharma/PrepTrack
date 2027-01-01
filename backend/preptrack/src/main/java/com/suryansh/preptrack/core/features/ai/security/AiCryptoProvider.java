package com.suryansh.preptrack.core.features.ai.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiCryptoProvider {
    private final AesGcmCryptoService cryptoService;

    public AiCryptoProvider(@Value("${app.ai.encryption-key:}") String base64Key) {
        this.cryptoService = (base64Key != null && !base64Key.isBlank())
                ? new AesGcmCryptoService(base64Key)
                : null;
    }

    public AesGcmCryptoService require() {
        if (cryptoService == null) {
            throw new IllegalStateException(
                    "AI_ENCRYPTION_KEY is not configured. Set a 32-byte Base64 key in the environment."
            );
        }
        return cryptoService;
    }

    public boolean isConfigured() {
        return cryptoService != null;
    }
}
