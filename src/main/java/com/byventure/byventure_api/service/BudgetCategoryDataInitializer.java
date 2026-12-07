package com.byventure.byventure_api.service;

import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Заполняет справочник категорий при старте приложения.
 * Повторный запуск не создаёт дубликаты.
 */
@Component
@Order(1)
public class BudgetCategoryDataInitializer implements ApplicationRunner {

    private final BudgetCategoryRepository budgetCategoryRepository;

    public BudgetCategoryDataInitializer(BudgetCategoryRepository budgetCategoryRepository) {
        this.budgetCategoryRepository = budgetCategoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seed("HOUSING", "Жилье", "housing");
        seed("FOOD", "Еда", "food");
        seed("TICKETS", "Билеты", "tickets");
        seed("ENTERTAINMENT", "Развлечения", "entertainment");
    }

    private void seed(String code, String name, String iconKey) {
        if (!budgetCategoryRepository.existsByCodeIgnoreCase(code)) {
            budgetCategoryRepository.save(new BudgetCategory(code, name, iconKey));
        }
    }
}
