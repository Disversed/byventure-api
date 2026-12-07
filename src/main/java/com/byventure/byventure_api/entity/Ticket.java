package com.byventure.byventure_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Бронь или билет на транспорт в рамках поездки.
 * Для типа BOOKING поля toAddress/toTime всегда null.
 */
@Entity
@Table(
        name = "tickets",
        indexes = {
                @Index(name = "idx_tickets_travel", columnList = "travel_id"),
                @Index(name = "idx_tickets_category", columnList = "category_id")
        }
)
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "travel_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tickets_travel")
    )
    private Travel travel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "category_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tickets_category")
    )
    private BudgetCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TicketType type;

    @Column(name = "title", nullable = false, length = 60)
    private String title;

    @Column(name = "ticket_date", nullable = false)
    private LocalDate ticketDate;

    @Column(name = "from_address", nullable = false, length = 120)
    private String fromAddress;

    @Column(name = "from_time", nullable = false)
    private LocalTime fromTime;

    @Column(name = "to_address", length = 120)
    private String toAddress;

    @Column(name = "to_time")
    private LocalTime toTime;

    protected Ticket() {
    }

    public Ticket(Travel travel,
                  BudgetCategory category,
                  TicketType type,
                  String title,
                  LocalDate ticketDate,
                  String fromAddress,
                  LocalTime fromTime,
                  String toAddress,
                  LocalTime toTime) {
        this.travel = travel;
        this.category = category;
        this.type = type;
        this.title = title;
        this.ticketDate = ticketDate;
        this.fromAddress = fromAddress;
        this.fromTime = fromTime;
        this.toAddress = toAddress;
        this.toTime = toTime;
    }

    public void update(BudgetCategory category,
                       TicketType type,
                       String title,
                       LocalDate ticketDate,
                       String fromAddress,
                       LocalTime fromTime,
                       String toAddress,
                       LocalTime toTime) {
        this.category = category;
        this.type = type;
        this.title = title;
        this.ticketDate = ticketDate;
        this.fromAddress = fromAddress;
        this.fromTime = fromTime;
        this.toAddress = toAddress;
        this.toTime = toTime;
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

    public TicketType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getTicketDate() {
        return ticketDate;
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public LocalTime getFromTime() {
        return fromTime;
    }

    public String getToAddress() {
        return toAddress;
    }

    public LocalTime getToTime() {
        return toTime;
    }
}
