package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateTicketRequest;
import com.byventure.byventure_api.dto.request.UpdateTicketRequest;
import com.byventure.byventure_api.dto.response.TicketResponse;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Ticket;
import com.byventure.byventure_api.entity.TicketType;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.TicketMapper;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import com.byventure.byventure_api.repository.TicketRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
public class TicketService {

    private final TravelService travelService;
    private final TicketRepository ticketRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final TicketMapper ticketMapper;

    public TicketService(TravelService travelService,
                         TicketRepository ticketRepository,
                         BudgetCategoryRepository budgetCategoryRepository,
                         TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                         TicketMapper ticketMapper) {
        this.travelService = travelService;
        this.ticketRepository = ticketRepository;
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.ticketMapper = ticketMapper;
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> list(Long travelId, String authorizationHeader) {
        Travel travel = travelService.requireReadableTravel(travelId, authorizationHeader);
        return ticketRepository.findAllByTravel_IdOrderByTicketDateAscFromTimeAscIdAsc(travel.getId())
                .stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    @Transactional
    public TicketResponse create(Long travelId,
                                 CreateTicketRequest request,
                                 String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        BudgetCategory category = requireCategory(request.categoryId());
        ensureCategorySelected(travel.getId(), category.getId());
        ToFields to = normalizeToFields(
                request.type(),
                request.toAddress(),
                request.fromTime(),
                request.toTime()
        );

        Ticket ticket = new Ticket(
                travel,
                category,
                request.type(),
                request.title().trim(),
                request.ticketDate(),
                request.fromAddress().trim(),
                request.fromTime(),
                to.address(),
                to.time()
        );
        ticketRepository.save(ticket);

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse update(Long travelId,
                                 Long ticketId,
                                 UpdateTicketRequest request,
                                 String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Ticket ticket = requireTicket(ticketId, travel.getId());
        BudgetCategory category = requireCategory(request.categoryId());
        ensureCategorySelected(travel.getId(), category.getId());
        ToFields to = normalizeToFields(
                request.type(),
                request.toAddress(),
                request.fromTime(),
                request.toTime()
        );

        ticket.update(
                category,
                request.type(),
                request.title().trim(),
                request.ticketDate(),
                request.fromAddress().trim(),
                request.fromTime(),
                to.address(),
                to.time()
        );

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public void delete(Long travelId, Long ticketId, String authorizationHeader) {
        Travel travel = travelService.requireOwnedTravel(travelId, authorizationHeader);
        Ticket ticket = requireTicket(ticketId, travel.getId());
        ticketRepository.delete(ticket);
    }

    private Ticket requireTicket(Long ticketId, Long travelId) {
        return ticketRepository.findByIdAndTravel_Id(ticketId, travelId)
                .orElseThrow(() -> ApiException.notFound("TICKET_NOT_FOUND", "Билет или бронь не найдены"));
    }

    private BudgetCategory requireCategory(Integer categoryId) {
        return budgetCategoryRepository.findById(categoryId)
                .orElseThrow(() -> ApiException.validation("categoryId", "Категория не найдена"));
    }

    private void ensureCategorySelected(Long travelId, Integer categoryId) {
        if (!travelBudgetCategoryRepository.existsByTravel_IdAndCategory_Id(travelId, categoryId)) {
            throw ApiException.validation(
                    "categoryId",
                    "Категория не выбрана для этой поездки"
            );
        }
    }

    /**
     * Для брони поля прибытия всегда пустые, для транспортного билета — обязательны.
     */
    private ToFields normalizeToFields(TicketType type,
                                       String toAddress,
                                       LocalTime fromTime,
                                       LocalTime toTime) {
        if (type != TicketType.TRANSPORT_TICKET) {
            return new ToFields(null, null);
        }
        if (toAddress == null || toAddress.isBlank()) {
            throw ApiException.validation("toAddress", "Введите адрес прибытия");
        }
        if (toTime == null) {
            throw ApiException.validation("toTime", "Выберите время прибытия");
        }
        if (fromTime != null && !toTime.isAfter(fromTime)) {
            throw ApiException.validation(
                    "toTime",
                    "Время прибытия должно быть позже времени отправления"
            );
        }
        return new ToFields(toAddress.trim(), toTime);
    }

    private record ToFields(String address, LocalTime time) {
    }
}
