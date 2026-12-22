package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateTravelRequest;
import com.byventure.byventure_api.dto.request.UpdateTravelRequest;
import com.byventure.byventure_api.dto.response.TravelListItemResponse;
import com.byventure.byventure_api.dto.response.TravelResponse;
import com.byventure.byventure_api.dto.response.UserResponse;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.entity.User;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.TravelMapper;
import com.byventure.byventure_api.repository.BudgetRepository;
import com.byventure.byventure_api.repository.EventRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
import com.byventure.byventure_api.repository.PublicationRepository;
import com.byventure.byventure_api.repository.TicketRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import com.byventure.byventure_api.repository.TravelRepository;
import com.byventure.byventure_api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TravelService {

    public static final int MAX_TRIP_DAYS = 60;

    private final TravelRepository travelRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final TravelMapper travelMapper;
    private final BudgetViewService budgetViewService;
    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final PublicationRepository publicationRepository;

    public TravelService(TravelRepository travelRepository,
                         UserRepository userRepository,
                         AuthService authService,
                         TravelMapper travelMapper,
                         BudgetViewService budgetViewService,
                         BudgetRepository budgetRepository,
                         ExpenseRepository expenseRepository,
                         EventRepository eventRepository,
                         TicketRepository ticketRepository,
                         TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                         PublicationRepository publicationRepository) {
        this.travelRepository = travelRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.travelMapper = travelMapper;
        this.budgetViewService = budgetViewService;
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.publicationRepository = publicationRepository;
    }

    @Transactional(readOnly = true)
    public List<TravelListItemResponse> list(String authorizationHeader) {
        User user = currentUser(authorizationHeader);
        return travelRepository.findAllByUser_IdOrderByStartDateDesc(user.getId())
                .stream()
                .map(travelMapper::toListItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public TravelResponse get(Long travelId, String authorizationHeader) {
        return toResponse(requireReadableTravel(travelId, authorizationHeader));
    }

    @Transactional(readOnly = true)
    public TravelResponse current(String authorizationHeader) {
        User user = currentUser(authorizationHeader);
        LocalDate today = LocalDate.now();

        Travel travel = travelRepository
                .findFirstByUser_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByStartDateDesc(
                        user.getId(),
                        today,
                        today
                )
                .or(() -> travelRepository.findFirstByUser_IdAndStartDateAfterOrderByStartDateAsc(
                        user.getId(),
                        today
                ))
                .or(() -> travelRepository.findFirstByUser_IdAndEndDateBeforeOrderByEndDateDesc(
                        user.getId(),
                        today
                ))
                .orElseThrow(() -> ApiException.notFound("TRAVEL_NOT_FOUND", "Поездка не найдена"));

        return toResponse(travel);
    }

    @Transactional
    public TravelResponse create(CreateTravelRequest request, String authorizationHeader) {
        User user = currentUser(authorizationHeader);
        validateDates(request.startDate(), request.endDate(), true);

        Travel travel = new Travel(
                user,
                request.title().trim(),
                request.startDate(),
                request.endDate()
        );
        travelRepository.save(travel);

        return toResponse(travel);
    }

    @Transactional
    public TravelResponse update(Long travelId,
                                 UpdateTravelRequest request,
                                 String authorizationHeader) {
        Travel travel = requireOwnedTravel(travelId, authorizationHeader);
        validateDates(request.startDate(), request.endDate(), false);

        travel.update(
                request.title().trim(),
                request.startDate(),
                request.endDate()
        );

        return toResponse(travel);
    }

    @Transactional
    public void delete(Long travelId, String authorizationHeader) {
        Travel travel = requireOwnedTravel(travelId, authorizationHeader);

        // Сначала удаляем дочерние записи, иначе FK не даст удалить поездку.
        ticketRepository.deleteAllByTravel_Id(travelId);
        eventRepository.deleteAllByTravel_Id(travelId);
        expenseRepository.deleteAllByTravel_Id(travelId);
        budgetRepository.deleteByTravel_Id(travelId);
        travelBudgetCategoryRepository.deleteAllByTravel_Id(travelId);
        travelRepository.delete(travel);
        travelRepository.flush();
    }

    /**
     * Возвращает поездку только если она принадлежит текущему пользователю.
     * Для чужих поездок намеренно отдаём 404, чтобы не раскрывать их существование.
     */
    @Transactional(readOnly = true)
    public Travel requireOwnedTravel(Long travelId, String authorizationHeader) {
        User user = currentUser(authorizationHeader);
        return travelRepository.findByIdAndUser_Id(travelId, user.getId())
                .orElseThrow(() -> ApiException.notFound("TRAVEL_NOT_FOUND", "Поездка не найдена"));
    }

    /**
     * Чтение поездки доступно владельцу и любому авторизованному пользователю,
     * если поездка опубликована в ленте. Изменение и удаление остаются только для владельца.
     */
    @Transactional(readOnly = true)
    public Travel requireReadableTravel(Long travelId, String authorizationHeader) {
        User user = currentUser(authorizationHeader);
        Travel owned = travelRepository.findByIdAndUser_Id(travelId, user.getId()).orElse(null);
        if (owned != null) {
            return owned;
        }
        if (publicationRepository.existsByTravelId(travelId)) {
            return travelRepository.findById(travelId)
                    .orElseThrow(() -> ApiException.notFound("TRAVEL_NOT_FOUND", "Поездка не найдена"));
        }
        throw ApiException.notFound("TRAVEL_NOT_FOUND", "Поездка не найдена");
    }

    private User currentUser(String authorizationHeader) {
        UserResponse userResponse = authService.currentUser(authorizationHeader);
        return userRepository.findById(userResponse.id())
                .orElseThrow(ApiException::unauthorized);
    }

    private TravelResponse toResponse(Travel travel) {
        return travelMapper.toResponse(travel, budgetViewService.build(travel));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate, boolean creating) {
        if (startDate == null || endDate == null) {
            throw ApiException.validation("startDate", "Укажите даты поездки");
        }
        if (endDate.isBefore(startDate)) {
            throw ApiException.validation("endDate", "Дата завершения раньше даты начала");
        }

        long durationDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if (durationDays > MAX_TRIP_DAYS) {
            throw ApiException.validation(
                    "endDate",
                    "Поездка не может быть длиннее " + MAX_TRIP_DAYS + " дней"
            );
        }
        if (creating && startDate.isBefore(LocalDate.now())) {
            throw ApiException.validation("startDate", "Дата начала не может быть в прошлом");
        }
    }
}
