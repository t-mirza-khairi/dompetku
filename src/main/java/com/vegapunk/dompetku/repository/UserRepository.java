package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
    Optional<User> findByGoogleId(String googleId);

    UUID id(UUID id);
}
