package com.vegapunk.dompetku.repository;

import com.vegapunk.dompetku.model.entity.Budget;
import com.vegapunk.dompetku.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    boolean existsByUsersAndCategories_Id(User user,  UUID categoryId);
}
