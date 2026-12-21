package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.UpdateBudgetRequest;
import com.byventure.byventure_api.dto.response.BudgetResponse;
import com.byventure.byventure_api.entity.Budget;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.entity.TravelBudgetCategory;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import com.byventure.byventure_api.repository.BudgetRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
import com.byventure.byventure_api.repository.TicketRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
public class BudgetService {

    private static final String DEFAULT_CURRENCY = "BYN";

    private final TravelService travelService;
    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final ExpenseRepository expenseRepository;
    private final TicketRepository ticketRepository;
    private final BudgetViewService budgetViewService;

    public BudgetService(TravelService travelService,
                         BudgetRepository budgetRepository,
                         BudgetCategoryRepository budgetCategoryRepository,
                         TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                         ExpenseRepository expenseRepository,
                         TicketRepository ticketRepository,
                         BudgetViewService budgetViewService) {
        this.travelService = travelService;
        this.budgetRepository = budgetRepository;
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.expenseRepository = expenseRepository;
        this.ticketRepository = ticketRepository;
        this.budgetViewService = budgetViewService;
    }

    @Transactional(readOnly = true)
    public BudgetResponse get(Long travelId, String authorizationHeader) {
        Travel travel = travelService.requireReadableTravel(travelId, authorizationHeader);
        BudgetResponse budget = budgetViewService.build(travel);
        if (budget == null) {
            throw ApiException.notFound("BUDGET_NOT_FOUND", "Бюджет поездки не найден");
        }
        return budget;
    }

    @Transactional
    public BudgetResponse update(Long travelId,
                                 UpdateBudgetRequest request,
                                 String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        MoneyRules.validateMax(request.totalAmount(), "totalAmount");

        Budget budget = budgetRepository.findByTravel_Id(travelId).orElse(null);
        String currency = resolveCurrency(
                request.currency(),
                budget == null ? DEFAULT_CURRENCY : budget.getCurrency()
        );

        if (budget == null) {
            budget = new Budget(travel, request.totalAmount(), currency);
        } else {
            budget.update(request.totalAmount(), currency);
        }
        budgetRepository.save(budget);

        applyCategories(travel, request.categoryIds());

        return budgetViewService.build(travel);
    }

    private void applyCategories(Travel travel, List<Integer> requestedCategoryIds) {
        List<TravelBudgetCategory> existingLinks =
                travelBudgetCategoryRepository.findAllByTravel_Id(travel.getId());

        if (requestedCategoryIds == null) {
            if (existingLinks.isEmpty()) {
                throw ApiException.validation("categoryIds", "Выберите хотя бы одну категорию");
            }
            return;
        }

        List<Integer> categoryIds = requestedCategoryIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (categoryIds.isEmpty()) {
            throw ApiException.validation("categoryIds", "Выберите хотя бы одну категорию");
        }

        List<BudgetCategory> categories = budgetCategoryRepository.findAllByIdIn(categoryIds);
        if (categories.size() != categoryIds.size()) {
            throw ApiException.validation("categoryIds", "Одна или несколько категорий не найдены");
        }

        Set<Integer> targetIds = new HashSet<>(categoryIds);
        Set<Integer> existingIds = new HashSet<>();

        List<TravelBudgetCategory> toRemove = existingLinks.stream()
                .filter(link -> !targetIds.contains(link.getCategory().getId()))
                .toList();

        for (TravelBudgetCategory link : toRemove) {
            Integer categoryId = link.getCategory().getId();
            if (expenseRepository.existsByTravel_IdAndCategory_Id(travel.getId(), categoryId)) {
                throw ApiException.conflict(
                        "CATEGORY_IN_USE",
                        "Нельзя убрать категорию, по которой уже есть траты"
                );
            }
            if (ticketRepository.existsByTravel_IdAndCategory_Id(travel.getId(), categoryId)) {
                throw ApiException.conflict(
                        "CATEGORY_IN_USE",
                        "Нельзя убрать категорию, по которой уже есть билеты или брони"
                );
            }
        }

        for (TravelBudgetCategory link : existingLinks) {
            existingIds.add(link.getCategory().getId());
        }

        List<TravelBudgetCategory> toAdd = categories.stream()
                .filter(category -> !existingIds.contains(category.getId()))
                .map(category -> new TravelBudgetCategory(travel, category))
                .toList();

        travelBudgetCategoryRepository.deleteAll(toRemove);
        travelBudgetCategoryRepository.saveAll(toAdd);
    }

    private String resolveCurrency(String requestedCurrency, String fallbackCurrency) {
        if (requestedCurrency == null || requestedCurrency.isBlank()) {
            return fallbackCurrency;
        }
        return requestedCurrency.toUpperCase(Locale.ROOT);
    }
}
