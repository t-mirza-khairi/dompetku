package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.RefreshToken;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    void deleteAllByUser(User user);
    Optional<RefreshToken> findBySelector(String selector);

    Optional<RefreshToken> findByUserEmail(String email);
}
