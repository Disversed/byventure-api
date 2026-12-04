package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByTravel_IdOrderByExpenseDateDescIdDesc(Long travelId);

    List<Expense> findAllByTravel_Id(Long travelId);

    Optional<Expense> findByIdAndTravel_Id(Long id, Long travelId);

    boolean existsByTravel_IdAndCategory_Id(Long travelId, Integer categoryId);

    void deleteAllByTravel_Id(Long travelId);
}
