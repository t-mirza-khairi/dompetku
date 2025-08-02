package com.vegapunk.dompetku.config;

import com.vegapunk.dompetku.config.properties.OAuth2ClientProperties;
import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.repository.RefreshTokenRepository;
import com.vegapunk.dompetku.repository.UserRepository;
import com.vegapunk.dompetku.security.CustomUserDetails;
import com.vegapunk.dompetku.security.factory.RefreshTokenFactory;
import com.vegapunk.dompetku.security.util.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final String DEFAULT_ERROR_CODE = "OAUTH2_PROCESSING_ERROR";
    private static final String DEFAULT_ERROR_MESSAGE = "An unexpected error occurred during OAuth2 login.";
    private static final int MAX_ERROR_MESSAGE_LENGTH_FOR_CLIENT = 100;

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final OAuth2ClientProperties oAuth2ClientProperties;
    private final RefreshTokenFactory refreshTokenFactory;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        try {
            var appUser = extractUserFromPrincipal(authentication);
            var userDetails = CustomUserDetails.createForLocalAuth(appUser);
            var accessToken = jwtService.generateAccessToken(userDetails);
            var refreshToken = refreshTokenFactory.createAndPersistRefreshToken(appUser);

            performRedirectToFrondEnd(request, response, accessToken, refreshToken);
        } catch (ApiException e) {
            handleAuthenticationFailure(request, response, e.getErrorCode().getCode(), e.getMessage());
        }
    }

    private User extractUserFromPrincipal(Authentication authentication){
        var principal = authentication.getPrincipal();

        if(principal instanceof CustomUserDetails customUserDetails) {
            return customUserDetails.user();
        }

        if (principal instanceof OAuth2User oAuth2User) {
            String email = oAuth2User.getAttribute("email");
            if(StringUtils.hasText(email)) {
                return userRepository
                    .findByEmail(email)
                    .orElseThrow(() -> new ApiException(ErrorCode.AUTH_USER_NOT_FOUND_FOR_ACTION));
            }
        }
        throw new ApiException(ErrorCode.GEN_INTERNAL_SERVER_ERROR, principal.getClass().getName());
    }

    private void performRedirectToFrondEnd(HttpServletRequest request, HttpServletResponse response, String accessToken, String refreshToken) throws IOException {
        var targetUrl = UriComponentsBuilder.fromUriString(oAuth2ClientProperties.frontendRedirectUrl())
            .queryParam("accessToken", accessToken)
            .queryParam("refreshToken", refreshToken)
            .build()
            .toUriString();

        clearAuthenticationAttributes(request);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private void handleAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, String errorCode, String clientMessage) throws IOException {
        var safeMesssage = StringUtils.hasText(clientMessage)
            ? clientMessage.substring(0, Math.min(clientMessage.length(), MAX_ERROR_MESSAGE_LENGTH_FOR_CLIENT))
            : "OAuth2 login process failed.";

        var errorRedirectUrl = UriComponentsBuilder.fromUriString(oAuth2ClientProperties.frontendErrorUrl())
            .queryParam("oauth_error_code", errorCode)
            .queryParam("oauth_error_message", safeMesssage)
            .build().toUriString();
        getRedirectStrategy().sendRedirect(request, response, errorRedirectUrl);
    }


}
