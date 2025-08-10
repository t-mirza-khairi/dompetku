package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Debt;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface DebtRepository extends JpaRepository<Debt, UUID> {

    BigDecimal findAmountById(UUID id);

    Optional<Debt> findByIdAndUsers(UUID id, User user);

    Page<Debt> findAllByUsers(Pageable pageable, User user);
}
