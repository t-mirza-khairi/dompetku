package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Category;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    boolean existsByUsersAndNameIgnoreCase(User user, String name);

    Page<Category> findByUsers(User user, Pageable pageable);

    Optional<Category> findByIdAndUsers(UUID id, User user);
}
