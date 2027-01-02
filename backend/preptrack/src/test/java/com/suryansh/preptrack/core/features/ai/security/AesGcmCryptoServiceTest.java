package com.suryansh.preptrack.core.features.ai.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AesGcmCryptoServiceTest {

    private static String randomBase64Key(int bytes) {
        byte[] key = new byte[bytes];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    @Test
    void encryptAndDecryptRoundTrip() {
        AesGcmCryptoService crypto = new AesGcmCryptoService(randomBase64Key(32));
        String apiKey = "sk-proj-testKey1234567890abcd";

        String encrypted = crypto.encrypt(apiKey);
        assertNotEquals(apiKey, encrypted);
        assertEquals(apiKey, crypto.decrypt(encrypted));
    }

    @Test
    void encryptUsesFreshRandomIvEachCall() {
        AesGcmCryptoService crypto = new AesGcmCryptoService(randomBase64Key(32));
        String apiKey = "sk-proj-same-plaintext";

        String first = crypto.encrypt(apiKey);
        String second = crypto.encrypt(apiKey);

        assertNotEquals(first, second);
        assertEquals(apiKey, crypto.decrypt(first));
        assertEquals(apiKey, crypto.decrypt(second));
    }

    @Test
    void decryptFailsOnTamperedCiphertext() {
        AesGcmCryptoService crypto = new AesGcmCryptoService(randomBase64Key(32));
        byte[] payload = Base64.getDecoder().decode(crypto.encrypt("sk-secret-value"));
        payload[payload.length - 1] ^= 0x01; // flip 1 bit in GCM tag

        String tampered = Base64.getEncoder().encodeToString(payload);
        assertThrows(IllegalStateException.class, () -> crypto.decrypt(tampered));
    }

    @Test
    void decryptFailsWithWrongKey() {
        AesGcmCryptoService writer = new AesGcmCryptoService(randomBase64Key(32));
        AesGcmCryptoService reader = new AesGcmCryptoService(randomBase64Key(32));

        String encrypted = writer.encrypt("sk-secret-value");
        assertThrows(IllegalStateException.class, () -> reader.decrypt(encrypted));
    }

    @Test
    void constructorRejectsInvalidKeyLength() {
        String shortKey = randomBase64Key(16);
        assertThrows(IllegalArgumentException.class, () -> new AesGcmCryptoService(shortKey));
        assertThrows(IllegalArgumentException.class, () -> new AesGcmCryptoService("   "));
    }

    @Test
    void decryptRejectsTruncatedPayload() {
        AesGcmCryptoService crypto = new AesGcmCryptoService(randomBase64Key(32));
        String tooShort = Base64.getEncoder().encodeToString(new byte[20]);
        assertThrows(IllegalArgumentException.class, () -> crypto.decrypt(tooShort));
    }

    @ParameterizedTest
    @CsvSource({
            "sk-proj-123456abcd, sk-...abcd",
            "AIzaSyTestKey9876, ...9876",
            "short, ****",
            "123456, ****"
    })
    void maskKeyFormatsSafely(String input, String expected) {
        assertEquals(expected, AesGcmCryptoService.maskKey(input));
    }
}
