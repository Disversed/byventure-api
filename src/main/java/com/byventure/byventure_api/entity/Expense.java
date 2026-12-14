package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Конкретная трата по поездке и категории бюджета.
 */
@Entity
@Table(
        name = "expenses",
        indexes = {
                @Index(name = "idx_expenses_travel", columnList = "travel_id"),
                @Index(name = "idx_expenses_category", columnList = "category_id")
        }
)
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "travel_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_expenses_travel")
    )
    private Travel travel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "category_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_expenses_category")
    )
    private BudgetCategory category;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Expense() {
    }

    public Expense(Travel travel,
                   BudgetCategory category,
                   String title,
                   BigDecimal amount,
                   LocalDate expenseDate) {
        this.travel = travel;
        this.category = category;
        this.title = title;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public void update(BudgetCategory category,
                       String title,
                       BigDecimal amount,
                       LocalDate expenseDate) {
        this.category = category;
        this.title = title;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    public Long getId() {
        return id;
    }

    public Travel getTravel() {
        return travel;
    }

    public BudgetCategory getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
