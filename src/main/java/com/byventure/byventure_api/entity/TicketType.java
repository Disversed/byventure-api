package com.byventure.byventure_api.entity;

/**
 * Тип записи в таблице tickets: бронь или билет на транспорт.
 * Для брони поля to_address/to_time не заполняются.
 */
public enum TicketType {
    BOOKING,
    TRANSPORT_TICKET
}
