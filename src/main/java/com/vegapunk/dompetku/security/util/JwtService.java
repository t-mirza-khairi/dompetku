package com.vegapunk.dompetku.security.util;

import com.vegapunk.dompetku.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final JwtProperties jwtProperties;

    private static final int EXPECTED_HS512_KEY_BYTES_LENGTH = 64;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
            .parser()
            .verifyWith(getSignInKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    public String generateAccessToken(UserDetails userDetails) {
        return generateAccessToken(new HashMap<>(), userDetails);
    }

    public String generateAccessToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtProperties.jwtExpiration());
    }

    public String generateRefreshToken(UserDetails userDetails) {
        log.warn("Generating JWT-based refresh token. Note: Primary refresh token mechanism in this project uses selector-verifier, not JWTs for refresh.");
        return buildToken(new HashMap<>(), userDetails, jwtProperties.refreshExpiration());
    }

   public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private String buildToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails,
        long expirationMillis
    ) {
        final ZonedDateTime now = ZonedDateTime.now();
        final ZonedDateTime expiryDate = now.plus(expirationMillis, ChronoUnit.MILLIS);

        return Jwts.builder()
            .claims(extraClaims)
            .subject(userDetails.getUsername())
            .issuedAt(Date.from(now.toInstant()))
            .expiration(Date.from(expiryDate.toInstant()))
            .signWith(getSignInKey(), Jwts.SIG.HS512)
            .compact();
    }

    private SecretKey getSignInKey() {
        final byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(jwtProperties.secretKey());
        } catch (IllegalArgumentException e) {
            String errorMessage = "Invalid Base64 secret key format.";
            log.error(errorMessage, e);
            throw new IllegalStateException(errorMessage, e);
        }

        if (keyBytes.length != EXPECTED_HS512_KEY_BYTES_LENGTH) {
            String errorMessage = String.format(
                "Invalid secret key length. Expected %d bytes (for HS512 algorithm), but got %d bytes.",
                EXPECTED_HS512_KEY_BYTES_LENGTH,
                keyBytes.length
            );
            log.error(errorMessage);
            throw new IllegalStateException(errorMessage);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
