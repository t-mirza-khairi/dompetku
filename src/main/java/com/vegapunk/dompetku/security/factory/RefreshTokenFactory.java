package com.vegapunk.dompetku.security.factory;

import com.nimbusds.jwt.JWT;
import com.vegapunk.dompetku.config.properties.JwtProperties;
import com.vegapunk.dompetku.model.entity.RefreshToken;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.repository.RefreshTokenRepository;
import com.vegapunk.dompetku.utils.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class RefreshTokenFactory {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    public String createAndPersistRefreshToken(User user) {
        refreshTokenRepository.deleteAllByUser(user);
        log.debug("Invalidated old refresh tokens for user '{}'.", user.getEmail());

        var rawToken = SecureUtil.generateSelectorVerifierToken();
        var tokenParts = SecureUtil.parseSelectorVerifierToken(rawToken);

        var newRefreshTokenEntity = new RefreshToken();
        newRefreshTokenEntity.setUser(user);
        newRefreshTokenEntity.setSelector(tokenParts.selector());
        newRefreshTokenEntity.setVerifierHash(passwordEncoder.encode(tokenParts.verifier()));
        newRefreshTokenEntity.setExpiryDate(LocalDateTime.now().plus(jwtProperties.refreshExpiration(), ChronoUnit.MILLIS));

        refreshTokenRepository.save(newRefreshTokenEntity);
        log.info("New refresh token created for user '{}'", user.getEmail());

        return rawToken;
    }
}
