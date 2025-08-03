package com.vegapunk.dompetku.service;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User processOAuth2User(OAuth2User oAuth2User){
        var email =  oAuth2User.<String>getAttribute("email");
        var name = oAuth2User.<String>getAttribute("name");
        var avatarUrl = oAuth2User.<String>getAttribute("picture");
        var googleId = oAuth2User.<String>getAttribute("sub");

        return userRepository.findByEmail(email)
            .map(user -> {
                user.setName(name);
                user.setAvatarUrl(avatarUrl);
                return userRepository.save(user);
            }).orElseGet(() -> {
                var user = User.builder()
                    .name(name)
                    .email(email)
                    .avatarUrl(avatarUrl)
                    .googleId(googleId)
                    .build();
                return userRepository.save(user);
            });
    }
}
