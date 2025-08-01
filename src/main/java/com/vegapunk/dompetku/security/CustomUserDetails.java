package com.vegapunk.dompetku.security;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record CustomUserDetails(
    User user,
    String passwordHash,
    OidcUser oidcUser
)
    implements UserDetails, OidcUser {

    public static CustomUserDetails createForLocalAuth(User user) {
        String password = user.getLocalCredentials() != null ? user.getLocalCredentials().getPassword() : null;
        return new CustomUserDetails(user, password, null);
    }

    public static CustomUserDetails createForOidc(User user, OidcUser oidcUser) {
        return new CustomUserDetails(user, null, oidcUser);
    }


    @Override
    public String getPassword() {
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        return this.user.getEmail();
    }

    @Override
    public boolean isEnabled() {
        return this.user.isEnabled();
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.user.getAccountLockedUntil() == null || LocalDateTime.now().isAfter(this.user.getAccountLockedUntil());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getRole().name()));
    }

    @Override
    public Map<String, Object> getAttributes() {
        return this.oidcUser != null ? this.oidcUser.getAttributes() : Map.of();
    }

    @Override
    public String getName() {
        return this.oidcUser != null ? this.oidcUser.getName() : this.user.getEmail();
    }

    @Override
    public Map<String, Object> getClaims() {
        return this.oidcUser != null ? this.oidcUser.getClaims() : Map.of();
    }

    @Override
    public OidcUserInfo getUserInfo() {
        return this.oidcUser != null ? this.oidcUser.getUserInfo() : null;
    }

    @Override
    public OidcIdToken getIdToken() {
        return this.oidcUser != null ? this.oidcUser.getIdToken() : null;
    }
}