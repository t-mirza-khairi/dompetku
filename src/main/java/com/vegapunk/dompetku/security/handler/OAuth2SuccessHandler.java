package com.vegapunk.dompetku.security.handler;

import com.vegapunk.dompetku.config.properties.OAuth2ClientProperties;
import com.vegapunk.dompetku.repository.RefreshTokenRepository;
import com.vegapunk.dompetku.repository.UserRepository;
import com.vegapunk.dompetku.security.util.JwtService;
import com.vegapunk.dompetku.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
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

    private final UserService userService;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
            var oAuth2User = (OAuth2User) authentication.getPrincipal();
            var user = userService.processOAuth2User(oAuth2User);
            var accessToken = jwtService.generateToken(user);
//            var refreshToken = refreshTokenFactory.createAndPersistRefreshToken(user);

//            performRedirectToFrondEnd(request, response, accessToken, refreshToken);
    }


    private void performRedirectToFrondEnd(HttpServletRequest request, HttpServletResponse response, String accessToken, String refreshToken) throws IOException {
        var targetUrl = UriComponentsBuilder.fromUriString(oAuth2ClientProperties.frontendRedirectUrl())
            .queryParam("accessToken", accessToken)
            .queryParam("refreshToken", refreshToken)
            .build()
            .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
