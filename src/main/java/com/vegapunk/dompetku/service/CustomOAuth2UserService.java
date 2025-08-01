package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.error.enums.ErrorCode;
import com.vegapunk.dompetku.error.exception.ApiException;
import com.vegapunk.dompetku.model.entity.SocialConnection;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.Role;
import com.vegapunk.dompetku.repository.UserRepository;
import com.vegapunk.dompetku.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        var oidcUser = super.loadUser(userRequest);
        Map<String, Object> attributes = oidcUser.getAttributes();
        var email = (String) attributes.get("email");

        if (!StringUtils.hasText(email)) {
            throw new ApiException(ErrorCode.AUTH_OAUTH2_PROCESSING_ERROR, "Email not found from OIDC provider.");
        }

        var provider = userRequest.getClientRegistration().getRegistrationId().toUpperCase();
        var providerId = oidcUser.getName();

        var appUser = userRepository
            .findBySocialConnection(provider, providerId)
            .orElseGet(() -> userRepository
                .findByEmail(email)
                .orElseGet(() -> createNewOAuthUser(email, attributes))
            );

        upsertSocialConnection(appUser, provider, providerId, attributes);

        appUser.setEnabled(true);
        userRepository.save(appUser);

        return CustomUserDetails.createForOidc(appUser, oidcUser);
    }

    private User createNewOAuthUser(String email, Map<String, Object> attributes) {
        return User.builder()
            .email(email)
            .name((String) attributes.get("given_name"))
            .enabled(true)
            .role(Role.USER)
            .build();
    }

    private void upsertSocialConnection(User user, String provider, String providerId, Map<String, Object> attributes) {
        var connection = user.getSocialConnections().stream()
            .filter(sc -> sc.getProvider().equals(provider))
            .findFirst()
            .orElseGet(() -> {
                SocialConnection newConnection = SocialConnection.builder()
                    .user(user)
                    .provider(provider)
                    .build();
                user.getSocialConnections().add(newConnection);
                return newConnection;
            });

        connection.setProviderId(providerId);
        connection.setDisplayName((String) attributes.get("name"));
        connection.setImageUrl((String) attributes.get("picture"));
    }
}