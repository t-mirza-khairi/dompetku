package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.RefreshToken;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.response.ApiResponse;
import com.vegapunk.dompetku.model.response.AuthResponse;
import com.vegapunk.dompetku.repository.RefreshTokenRepository;
import com.vegapunk.dompetku.security.config.properties.JwtProperties;
import com.vegapunk.dompetku.security.util.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final JwtService jwtService;

    @Transactional
    public String generateNewRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);

        var rawToken = UUID.randomUUID().toString();
        var hashedToken = hashToken(rawToken);

        var refreshTokenEntity = RefreshToken.builder()
            .user(user)
            .token(hashedToken)
            .expiryDate(Instant.now().plus(jwtProperties.refreshTokenExpiration()))
            .build();

        refreshTokenRepository.save(refreshTokenEntity);
        return rawToken;
    }

    @Transactional
    public ApiResponse<AuthResponse> rotate(String oldRawToken) {
        var oldHashedToken = hashToken(oldRawToken);
        var tokenEntity = refreshTokenRepository.findByToken(oldHashedToken)
            .orElseThrow(() -> new ApiException(ErrorCode.TOKEN_EXPIRED, "Refresh token not found or already used. Please sign in again."));

        verifyExpiration(tokenEntity);
        var user = tokenEntity.getUser();

        refreshTokenRepository.delete(tokenEntity);

        var newAccessToken = jwtService.generateToken(user);
        var newRefreshToken = generateNewRefreshToken(user);

        return ApiResponse.<AuthResponse>builder()
            .data(AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build()
            )
            .build();
    }

    private void verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new ApiException(ErrorCode.TOKEN_EXPIRED, "Refresh token was expired. Please sign in again.");
        }
    }

    private String hashToken(String token) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            var hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Fatal error: Could not find SHA-256 algorithm", e);
        }
    }
}