package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Справочник категорий бюджета. Категории общие для всех поездок,
 * а набор категорий конкретной поездки хранится в travel_budget_categories.
 */
@Entity
@Table(
        name = "budget_categories",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_budget_categories_code", columnNames = "code")
        }
)
public class BudgetCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "icon_key", length = 50)
    private String iconKey;

    protected BudgetCategory() {
    }

    public BudgetCategory(String code, String name, String iconKey) {
        this.code = code;
        this.name = name;
        this.iconKey = iconKey;
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getIconKey() {
        return iconKey;
    }
}
