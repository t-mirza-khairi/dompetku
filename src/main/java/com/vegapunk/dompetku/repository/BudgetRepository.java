package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Budget;
import com.vegapunk.dompetku.model.entity.User;
import com.vegapunk.dompetku.model.response.BudgetStatusDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    boolean existsByUsersAndCategories_Id(User user,  UUID categoryId);

    @Query("""
    SELECT new com.vegapunk.dompetku.model.response.BudgetStatusDTO(b.categories.name, SUM(b.amount))
    FROM Budget b WHERE b.users = :user
    AND b.periodYear = :year
    AND b.periodMonth = :month
    AND b.categories IS NOT NULL 
    GROUP BY b.categories.name
""")
    List<BudgetStatusDTO> findByUsersAndPeriodYearAndPeriodMonth(User user, Integer year, Integer month);
}
