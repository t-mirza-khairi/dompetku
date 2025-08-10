package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Account;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    boolean existsByUsersAndNameIgnoreCaseAndDeletedAtIsNull
        (User user, String name);

    Page<Account> findByUsersAndDeletedAtIsNull(User user, Pageable pageable);

    Optional<Account> findByIdAndUsersAndDeletedAtIsNull(UUID id, User user);

    @Modifying
    @Query("UPDATE Account a SET a.deletedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    void softDelete(@Param("id") UUID id);

    Optional<Account> findByIdAndUsers(UUID id, User user);
}
