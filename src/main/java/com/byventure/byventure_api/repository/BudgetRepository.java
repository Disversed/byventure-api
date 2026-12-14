package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByTravel_Id(Long travelId);

    void deleteByTravel_Id(Long travelId);
}
