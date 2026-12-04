package com.byventure.byventure_api.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

/**
 * Выбранная категория бюджета конкретной поездки.
 */
@Entity
@Table(name = "travel_budget_categories")
public class TravelBudgetCategory {

    @EmbeddedId
    private TravelBudgetCategoryId id;

    @MapsId("travelId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "travel_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_travel_budget_categories_travel")
    )
    private Travel travel;

    @MapsId("categoryId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "category_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_travel_budget_categories_category")
    )
    private BudgetCategory category;

    protected TravelBudgetCategory() {
    }

    public TravelBudgetCategory(Travel travel, BudgetCategory category) {
        this.id = new TravelBudgetCategoryId(travel.getId(), category.getId());
        this.travel = travel;
        this.category = category;
    }

    public TravelBudgetCategoryId getId() {
        return id;
    }

    public Travel getTravel() {
        return travel;
    }

    public BudgetCategory getCategory() {
        return category;
    }
}
