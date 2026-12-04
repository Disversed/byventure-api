package com.byventure.byventure_api.repository;

import com.byventure.byventure_api.entity.BudgetCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BudgetCategoryRepository extends JpaRepository<BudgetCategory, Integer> {

    List<BudgetCategory> findAllByOrderByIdAsc();

    Optional<BudgetCategory> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<BudgetCategory> findAllByIdIn(Collection<Integer> ids);
}
