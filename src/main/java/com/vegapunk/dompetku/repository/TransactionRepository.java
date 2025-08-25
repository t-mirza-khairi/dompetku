package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Transaction;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.response.CategoryExpenseDTO;
import com.vegapunk.dompetku.model.response.SpendingBudgetDTO;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Page<Transaction> findByAccounts_Users_Id(UUID userId, Pageable pageable);

    Optional<Transaction> findByIdAndAccounts_Users_Id(UUID id, UUID userId);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.accounts.users = :user
          AND t.type = 'INCOME'
          AND t.transactionDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getTotalIncome(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.accounts.users = :user
          AND t.type = 'EXPENSE'
          AND t.transactionDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getTotalExpense(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT new com.vegapunk.dompetku.model.response.CategoryExpenseDTO(t.categories.name, SUM(t.amount))
        FROM Transaction t
        WHERE t.accounts.users = :user
          AND t.type = 'EXPENSE'
          AND t.transactionDate BETWEEN :startDate AND :endDate
        GROUP BY t.categories.name
        ORDER BY SUM(t.amount) DESC
    """)
    List<CategoryExpenseDTO> getExpenseByCategory(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
    SELECT new com.vegapunk.dompetku.model.response.SpendingBudgetDTO(t.categories.name, SUM(t.amount))
     FROM  Transaction t WHERE t.accounts.users = :user
     AND t.accounts.deletedAt IS NULL 
     AND t.type = "EXPENSE"
     AND t.transactionDate BETWEEN :startDate AND :endDate
     AND t.categories.id IS NOT NULL
     GROUP BY t.categories.name
""")
    List<SpendingBudgetDTO> getTotalSpentByCategory(
        @Param("user") User user,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
}
