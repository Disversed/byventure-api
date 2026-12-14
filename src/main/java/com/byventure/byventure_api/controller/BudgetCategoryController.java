package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.response.BudgetCategoryResponse;
import com.byventure.byventure_api.service.BudgetCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budget-categories")
public class BudgetCategoryController {

    private final BudgetCategoryService budgetCategoryService;

    public BudgetCategoryController(BudgetCategoryService budgetCategoryService) {
        this.budgetCategoryService = budgetCategoryService;
    }

    @GetMapping
    public List<BudgetCategoryResponse> list() {
        return budgetCategoryService.list();
    }
}
