package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Transaction;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Page<Transaction> findByAccounts_Users_Id(UUID userId, Pageable pageable);

    Optional<Transaction> findByIdAndAccounts_Users_Id(UUID id, UUID userId);
}
