package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateExpenseRequest;
import com.byventure.byventure_api.dto.request.UpdateExpenseRequest;
import com.byventure.byventure_api.dto.response.ExpenseResponse;
import com.byventure.byventure_api.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travels/{travelId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public List<ExpenseResponse> list(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return expenseService.list(travelId, authorizationHeader);
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(
            @PathVariable("travelId") Long travelId,
            @Valid @RequestBody CreateExpenseRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(expenseService.create(travelId, request, authorizationHeader));
    }

    @PutMapping("/{expenseId}")
    public ExpenseResponse update(
            @PathVariable("travelId") Long travelId,
            @PathVariable("expenseId") Long expenseId,
            @Valid @RequestBody UpdateExpenseRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return expenseService.update(travelId, expenseId, request, authorizationHeader);
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> delete(
            @PathVariable("travelId") Long travelId,
            @PathVariable("expenseId") Long expenseId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        expenseService.delete(travelId, expenseId, authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
