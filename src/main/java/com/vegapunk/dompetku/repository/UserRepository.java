package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);
    Optional<User> findByGoogleId(String googleId);
}
