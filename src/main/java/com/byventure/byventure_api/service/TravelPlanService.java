package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateEventRequest;
import com.byventure.byventure_api.dto.request.CreateTicketRequest;
import com.byventure.byventure_api.dto.request.CreateTravelPlanRequest;
import com.byventure.byventure_api.dto.request.CreateTravelRequest;
import com.byventure.byventure_api.dto.request.UpdateBudgetRequest;
import com.byventure.byventure_api.dto.response.TravelResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Создаёт маршрут целиком: поездку, бюджет, события и билеты.
 * Выполняется в одной транзакции, поэтому при ошибке в любом элементе
 * не остаётся частично сохранённых данных.
 */
@Service
public class TravelPlanService {

    private final TravelService travelService;
    private final BudgetService budgetService;
    private final EventService eventService;
    private final TicketService ticketService;

    public TravelPlanService(TravelService travelService,
                             BudgetService budgetService,
                             EventService eventService,
                             TicketService ticketService) {
        this.travelService = travelService;
        this.budgetService = budgetService;
        this.eventService = eventService;
        this.ticketService = ticketService;
    }

    @Transactional
    public TravelResponse create(CreateTravelPlanRequest request, String authorizationHeader) {
        TravelResponse travel = travelService.create(
                new CreateTravelRequest(
                        request.title(),
                        request.startDate(),
                        request.endDate()
                ),
                authorizationHeader
        );

        budgetService.update(
                travel.id(),
                new UpdateBudgetRequest(
                        request.budget().totalAmount(),
                        request.budget().currency(),
                        request.budget().categoryIds()
                ),
                authorizationHeader
        );

        if (request.events() != null) {
            for (CreateEventRequest event : request.events()) {
                eventService.create(travel.id(), event, authorizationHeader);
            }
        }
        if (request.tickets() != null) {
            for (CreateTicketRequest ticket : request.tickets()) {
                ticketService.create(travel.id(), ticket, authorizationHeader);
            }
        }

        return travelService.get(travel.id(), authorizationHeader);
    }
}
