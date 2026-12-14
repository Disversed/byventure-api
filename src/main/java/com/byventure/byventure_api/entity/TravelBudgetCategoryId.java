package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * Составной ключ таблицы travel_budget_categories.
 */
@Embeddable
public class TravelBudgetCategoryId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "travel_id", nullable = false)
    private Long travelId;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    protected TravelBudgetCategoryId() {
    }

    public TravelBudgetCategoryId(Long travelId, Integer categoryId) {
        this.travelId = travelId;
        this.categoryId = categoryId;
    }

    public Long getTravelId() {
        return travelId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TravelBudgetCategoryId that)) {
            return false;
        }
        return Objects.equals(travelId, that.travelId)
                && Objects.equals(categoryId, that.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(travelId, categoryId);
    }
}
