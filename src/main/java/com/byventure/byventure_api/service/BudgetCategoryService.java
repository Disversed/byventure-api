package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.response.BudgetCategoryResponse;
import com.byventure.byventure_api.mapper.BudgetCategoryMapper;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BudgetCategoryService {

    private final BudgetCategoryRepository budgetCategoryRepository;
    private final BudgetCategoryMapper budgetCategoryMapper;

    public BudgetCategoryService(BudgetCategoryRepository budgetCategoryRepository,
                                 BudgetCategoryMapper budgetCategoryMapper) {
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.budgetCategoryMapper = budgetCategoryMapper;
    }

    @Transactional(readOnly = true)
    public List<BudgetCategoryResponse> list() {
        return budgetCategoryRepository.findAllByOrderByIdAsc()
                .stream()
                .map(budgetCategoryMapper::toResponse)
                .toList();
    }
}
