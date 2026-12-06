package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.UpdateBudgetRequest;
import com.byventure.byventure_api.dto.response.BudgetResponse;
import com.byventure.byventure_api.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/travels/{travelId}/budget")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public BudgetResponse get(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return budgetService.get(travelId, authorizationHeader);
    }

    @PutMapping
    public BudgetResponse update(
            @PathVariable("travelId") Long travelId,
            @Valid @RequestBody UpdateBudgetRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return budgetService.update(travelId, request, authorizationHeader);
    }
}
