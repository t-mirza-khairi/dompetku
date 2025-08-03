package com.vegapunk.dompetku.security.handler;

import com.vegapunk.dompetku.security.config.properties.OAuth2ClientProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2FailureHandler extends SimpleUrlAuthenticationFailureHandler {
    private final OAuth2ClientProperties oAuth2ClientProperties;
    @Override
    public void onAuthenticationFailure(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception
    ) throws IOException {
        log.warn("OAuth2 Authentication failed: {}", exception.getMessage());

        String errorCode = "unknown_error";

        if (exception instanceof OAuth2AuthenticationException oAuth2Exception) {
            errorCode = oAuth2Exception.getError().getErrorCode();
        }

        var targetUrl = UriComponentsBuilder.fromUriString(oAuth2ClientProperties.frontendErrorUrl())
            .queryParam("error", errorCode)
            .build()
            .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
