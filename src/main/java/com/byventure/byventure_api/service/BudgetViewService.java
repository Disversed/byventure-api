package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.response.BudgetCategoryBreakdownResponse;
import com.byventure.byventure_api.dto.response.BudgetResponse;
import com.byventure.byventure_api.entity.Budget;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Expense;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.entity.TravelBudgetCategory;
import com.byventure.byventure_api.mapper.BudgetCategoryMapper;
import com.byventure.byventure_api.repository.BudgetRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Собирает представление бюджета поездки: лимит, траты и разбивку по категориям.
 */
@Service
public class BudgetViewService {

    private static final BigDecimal ZERO_AMOUNT = new BigDecimal("0.00");

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final BudgetCategoryMapper budgetCategoryMapper;

    public BudgetViewService(BudgetRepository budgetRepository,
                             ExpenseRepository expenseRepository,
                             TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                             BudgetCategoryMapper budgetCategoryMapper) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.budgetCategoryMapper = budgetCategoryMapper;
    }

    @Transactional(readOnly = true)
    public BudgetResponse build(Travel travel) {
        Optional<Budget> optionalBudget = budgetRepository.findByTravel_Id(travel.getId());
        if (optionalBudget.isEmpty()) {
            return null;
        }

        Budget budget = optionalBudget.get();
        List<Expense> expenses = expenseRepository.findAllByTravel_Id(travel.getId());

        Map<Integer, BigDecimal> spentByCategory = new LinkedHashMap<>();
        for (Expense expense : expenses) {
            spentByCategory.merge(
                    expense.getCategory().getId(),
                    expense.getAmount(),
                    BigDecimal::add
            );
        }

        BigDecimal spentAmount = spentByCategory.values()
                .stream()
                .reduce(ZERO_AMOUNT, BigDecimal::add);

        Map<Integer, BudgetCategory> categories = new LinkedHashMap<>();
        for (TravelBudgetCategory link : travelBudgetCategoryRepository.findAllByTravel_Id(travel.getId())) {
            categories.put(link.getCategory().getId(), link.getCategory());
        }
        for (Expense expense : expenses) {
            categories.putIfAbsent(expense.getCategory().getId(), expense.getCategory());
        }

        List<BudgetCategoryBreakdownResponse> categoryBreakdown = categories.values()
                .stream()
                .sorted(Comparator.comparing(BudgetCategory::getId))
                .map(category -> budgetCategoryMapper.toBreakdown(
                        category,
                        spentByCategory.getOrDefault(category.getId(), ZERO_AMOUNT)
                ))
                .toList();

        return new BudgetResponse(
                budget.getId(),
                budget.getTotalAmount(),
                budget.getCurrency(),
                spentAmount,
                budget.getTotalAmount().subtract(spentAmount),
                budget.getUpdatedAt(),
                categoryBreakdown
        );
    }
}
