package com.suryansh.preptrack.core.features.ai.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class AesGcmCryptoService {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;   // 96-bit nonce (GCM standard)
    private static final int TAG_LENGTH_BITS = 128;  // 16-byte authentication tag
    private static final int MIN_PAYLOAD_BYTES = IV_LENGTH_BYTES + (TAG_LENGTH_BITS / 8);

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmCryptoService(String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            throw new IllegalArgumentException("Base key is null or blank");
        }
        final byte[] decoded = Base64.getDecoder().decode(base64Key.trim());
        if (decoded.length != 32) {
            throw new IllegalArgumentException("Base key must be 32 bytes (256-bit AES)");
        }
        this.secretKey = new SecretKeySpec(decoded, "AES");
    }

    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException("Plaintext cannot be null or blank");
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, iv));

            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(iv.length + ciphertext.length);
            buffer.put(iv);
            buffer.put(ciphertext);

            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to encrypt value", e);
        }
    }

    public String decrypt(String encryptedBase64) {
        if (encryptedBase64 == null || encryptedBase64.isBlank()) {
            throw new IllegalArgumentException("Encrypted value cannot be null or blank");
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(encryptedBase64);
            if (bytes.length <= MIN_PAYLOAD_BYTES) {
                throw new IllegalArgumentException("Encrypted data is too short");
            }

            byte[] iv = Arrays.copyOfRange(bytes, 0, IV_LENGTH_BYTES);
            byte[] ciphertextWithTag = Arrays.copyOfRange(bytes, IV_LENGTH_BYTES, bytes.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, iv));

            byte[] plaintextBytes = cipher.doFinal(ciphertextWithTag);
            return new String(plaintextBytes, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    public static String maskKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 6) {
            return "****";
        }
        String prefix = apiKey.startsWith("sk-") ? "sk-" : "";
        String suffix = apiKey.substring(apiKey.length() - 4);
        return prefix + "..." + suffix;
    }
}
