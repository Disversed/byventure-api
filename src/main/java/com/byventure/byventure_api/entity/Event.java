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
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Событие поездки: что происходит, где и когда.
 * События принадлежат поездке и удаляются вместе с ней.
 */
@Entity
@Table(
        name = "events",
        indexes = {
                @Index(name = "idx_events_travel", columnList = "travel_id")
        }
)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "travel_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_events_travel")
    )
    private Travel travel;

    @Column(name = "title", nullable = false, length = 60)
    private String title;

    @Column(name = "address", nullable = false, length = 120)
    private String address;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "event_time", nullable = false)
    private LocalTime eventTime;

    protected Event() {
    }

    public Event(Travel travel,
                 String title,
                 String address,
                 LocalDate eventDate,
                 LocalTime eventTime) {
        this.travel = travel;
        this.title = title;
        this.address = address;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
    }

    public void update(String title,
                       String address,
                       LocalDate eventDate,
                       LocalTime eventTime) {
        this.title = title;
        this.address = address;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
    }

    public Long getId() {
        return id;
    }

    public Travel getTravel() {
        return travel;
    }

    public String getTitle() {
        return title;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }
}
