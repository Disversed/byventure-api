package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateExpenseRequest;
import com.byventure.byventure_api.dto.request.UpdateExpenseRequest;
import com.byventure.byventure_api.dto.response.ExpenseResponse;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Expense;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.ExpenseMapper;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseService {

    private final TravelService travelService;
    private final ExpenseRepository expenseRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final ExpenseMapper expenseMapper;

    public ExpenseService(TravelService travelService,
                          ExpenseRepository expenseRepository,
                          BudgetCategoryRepository budgetCategoryRepository,
                          TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                          ExpenseMapper expenseMapper) {
        this.travelService = travelService;
        this.expenseRepository = expenseRepository;
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.expenseMapper = expenseMapper;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(Long travelId, String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        return expenseRepository.findAllByTravel_IdOrderByExpenseDateDescIdDesc(travel.getId())
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    @Transactional
    public ExpenseResponse create(Long travelId,
                                  CreateExpenseRequest request,
                                  String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        BudgetCategory category = requireCategory(request.categoryId());
        ensureCategorySelected(travel.getId(), category.getId());
        MoneyRules.validateMax(request.amount(), "amount");

        Expense expense = new Expense(
                travel,
                category,
                request.title().trim(),
                request.amount(),
                request.expenseDate()
        );
        expenseRepository.save(expense);

        return expenseMapper.toResponse(expense);
    }

    @Transactional
    public ExpenseResponse update(Long travelId,
                                  Long expenseId,
                                  UpdateExpenseRequest request,
                                  String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Expense expense = requireExpense(expenseId, travel.getId());
        BudgetCategory category = requireCategory(request.categoryId());
        ensureCategorySelected(travel.getId(), category.getId());
        MoneyRules.validateMax(request.amount(), "amount");

        expense.update(
                category,
                request.title().trim(),
                request.amount(),
                request.expenseDate()
        );

        return expenseMapper.toResponse(expense);
    }

    @Transactional
    public void delete(Long travelId, Long expenseId, String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Expense expense = requireExpense(expenseId, travel.getId());
        expenseRepository.delete(expense);
    }

    private Expense requireExpense(Long expenseId, Long travelId) {
        return expenseRepository.findByIdAndTravel_Id(expenseId, travelId)
                .orElseThrow(() -> ApiException.notFound("EXPENSE_NOT_FOUND", "Трата не найдена"));
    }

    private BudgetCategory requireCategory(Integer categoryId) {
        return budgetCategoryRepository.findById(categoryId)
                .orElseThrow(() -> ApiException.validation("categoryId", "Категория не найдена"));
    }

    private void ensureCategorySelected(Long travelId, Integer categoryId) {
        if (!travelBudgetCategoryRepository.existsByTravel_IdAndCategory_Id(travelId, categoryId)) {
            throw ApiException.validation(
                    "categoryId",
                    "Категория не выбрана для этой поездки"
            );
        }
    }
}
