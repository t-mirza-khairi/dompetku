package com.vegapunk.dompetku.utils;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import io.micrometer.common.util.StringUtils;

import java.security.SecureRandom;
import java.util.Base64;

public class SecureUtil {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    public static String generateSecureRandomToken(int byteLength) {
        byte[] randomBytes = new byte[byteLength];
        SECURE_RANDOM.nextBytes(randomBytes);
        return BASE64_URL_ENCODER.encodeToString(randomBytes);
    }

    public static String generateSecureOTP() {
        return String.format("%06d", SECURE_RANDOM.nextInt(999999));
    }

    public static String generateSecureToken() {
        return generateSecureRandomToken(32);
    }

    public static String generateSelectorVerifierToken() {
        var selector = generateSecureRandomToken(16);
        var verifier = generateSecureRandomToken(32);
        return selector + ":" + verifier;
    }

    public static ParsedSelectorVerifierToken parseSelectorVerifierToken(String rawToken) {
        if (StringUtils.isEmpty(rawToken)) {
            throw new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
        }
        String[] parts = rawToken.split(":", 2);
        if (parts.length != 2 || StringUtils.isEmpty(parts[0]) || StringUtils.isEmpty(parts[1])) {
            throw new ApiException(ErrorCode.AUTH_INVALID_REFRESH_TOKEN);
        }
        return new ParsedSelectorVerifierToken(parts[0], parts[1]);
    }

    public record ParsedSelectorVerifierToken(
        String selector,
        String verifier
    ) { }
}