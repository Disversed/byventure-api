package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.TravelBudgetCategory;
import com.byventure.byventure_api.entity.TravelBudgetCategoryId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TravelBudgetCategoryRepository
        extends JpaRepository<TravelBudgetCategory, TravelBudgetCategoryId> {

    List<TravelBudgetCategory> findAllByTravel_Id(Long travelId);

    Optional<TravelBudgetCategory> findByTravel_IdAndCategory_Id(Long travelId, Integer categoryId);

    boolean existsByTravel_IdAndCategory_Id(Long travelId, Integer categoryId);

    void deleteAllByTravel_Id(Long travelId);
}
