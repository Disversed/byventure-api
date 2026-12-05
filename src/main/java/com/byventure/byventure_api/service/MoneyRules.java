package com.byventure.byventure_api.service;

import com.byventure.byventure_api.exception.ApiException;

import java.math.BigDecimal;

/**
 * Общие правила для денежных сумм бюджета и трат.
 */
public final class MoneyRules {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("100000000");

    private MoneyRules() {
    }

    public static void validateMax(BigDecimal amount, String field) {
        if (amount == null) {
            throw ApiException.validation(field, "Введите сумму");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw ApiException.validation(field, "Слишком большая сумма");
        }
    }
}
