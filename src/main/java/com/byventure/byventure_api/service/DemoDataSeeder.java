package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateEventRequest;
import com.byventure.byventure_api.dto.request.CreateExpenseRequest;
import com.byventure.byventure_api.dto.request.CreatePublicationRequest;
import com.byventure.byventure_api.dto.request.CreateTicketRequest;
import com.byventure.byventure_api.dto.request.CreateTravelPlanBudgetRequest;
import com.byventure.byventure_api.dto.request.CreateTravelPlanRequest;
import com.byventure.byventure_api.dto.request.UpdateTravelRequest;
import com.byventure.byventure_api.dto.response.TravelResponse;
import com.byventure.byventure_api.entity.AuthSession;
import com.byventure.byventure_api.entity.Budget;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Event;
import com.byventure.byventure_api.entity.Expense;
import com.byventure.byventure_api.entity.Ticket;
import com.byventure.byventure_api.entity.TicketType;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.entity.TravelBudgetCategory;
import com.byventure.byventure_api.entity.User;
import com.byventure.byventure_api.repository.AuthSessionRepository;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import com.byventure.byventure_api.repository.BudgetRepository;
import com.byventure.byventure_api.repository.EventRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
import com.byventure.byventure_api.repository.PublicationRepository;
import com.byventure.byventure_api.repository.TicketRepository;
import com.byventure.byventure_api.repository.TravelBudgetCategoryRepository;
import com.byventure.byventure_api.repository.TravelRepository;
import com.byventure.byventure_api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Заполняет dev-базу демонстрационными пользователями, поездками,
 * бюджетами, тратами, событиями и билетами. Повторный запуск не создаёт дубликаты.
 */
@Component
@Profile("dev")
@Order(2)
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String DEMO_PASSWORD = "Password1!";
    private static final String TARGET_USERNAME = "AbrahamBif";

    private final UserRepository userRepository;
    private final TravelRepository travelRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final ExpenseRepository expenseRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final PublicationRepository publicationRepository;
    private final AuthSessionRepository authSessionRepository;
    private final TravelService travelService;
    private final TravelPlanService travelPlanService;
    private final PublicationService publicationService;
    private final ExpenseService expenseService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          TravelRepository travelRepository,
                          BudgetRepository budgetRepository,
                          BudgetCategoryRepository budgetCategoryRepository,
                          TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                          ExpenseRepository expenseRepository,
                          EventRepository eventRepository,
                          TicketRepository ticketRepository,
                          PublicationRepository publicationRepository,
                          AuthSessionRepository authSessionRepository,
                          TravelService travelService,
                          TravelPlanService travelPlanService,
                          PublicationService publicationService,
                          ExpenseService expenseService,
                          TokenService tokenService,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.travelRepository = travelRepository;
        this.budgetRepository = budgetRepository;
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.expenseRepository = expenseRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.publicationRepository = publicationRepository;
        this.authSessionRepository = authSessionRepository;
        this.travelService = travelService;
        this.travelPlanService = travelPlanService;
        this.publicationService = publicationService;
        this.expenseService = expenseService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        LocalDate today = LocalDate.now();

        User anna = ensureUser("demo_anna", "anna.demo@example.com");
        seedTravel(anna, new TravelSeed(
                "Зимний Минск",
                today.minusDays(3),
                today.plusDays(4),
                new BigDecimal("1500.00"),
                List.of("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT"),
                List.of(
                        new ExpenseSeed("HOUSING", "Отель «Минск»", new BigDecimal("620.00"), today.minusDays(3)),
                        new ExpenseSeed("FOOD", "Ужин в центре", new BigDecimal("85.50"), today.minusDays(2)),
                        new ExpenseSeed("ENTERTAINMENT", "Музей истории Минска", new BigDecimal("30.00"), today.minusDays(1))
                ),
                List.of(
                        new EventSeed("Экскурсия в художественный музей", "ул. Ленина, 20", today.minusDays(2), LocalTime.of(11, 0)),
                        new EventSeed("Ужин в «Васильках»", "пр. Независимости, 16", today.minusDays(1), LocalTime.of(19, 0)),
                        new EventSeed("Прогулка по Верхнему городу", "пл. Свободы, 2", today, LocalTime.of(15, 0))
                ),
                List.of(
                        new TicketSeed(TicketType.TRANSPORT_TICKET, "TICKETS", "Поезд в Минск",
                                today.minusDays(3), "Гомель-Пассажирский", LocalTime.of(7, 10),
                                "Минск-Пассажирский", LocalTime.of(10, 45)),
                        new TicketSeed(TicketType.BOOKING, "HOUSING", "Отель «Минск»",
                                today.minusDays(3), "пр. Независимости, 11", LocalTime.of(14, 0),
                                null, null)
                )
        ));
        seedTravel(anna, new TravelSeed(
                "Брест на выходные",
                today.plusDays(14),
                today.plusDays(16),
                new BigDecimal("800.00"),
                List.of("HOUSING", "FOOD", "TICKETS"),
                List.of(
                        new ExpenseSeed("TICKETS", "Ж/д билеты Минск — Брест", new BigDecimal("140.00"), today.minusDays(1)),
                        new ExpenseSeed("HOUSING", "Бронь квартиры", new BigDecimal("200.00"), today)
                ),
                List.of(
                        new EventSeed("Прогулка по Брестской крепости", "Брестская крепость", today.plusDays(14), LocalTime.of(10, 0)),
                        new EventSeed("Обед на Советской", "ул. Советская, 25", today.plusDays(14), LocalTime.of(14, 30)),
                        new EventSeed("Экскурсия по Беловежской пуще", "Беловежская пуща", today.plusDays(15), LocalTime.of(11, 0))
                ),
                List.of(
                        new TicketSeed(TicketType.TRANSPORT_TICKET, "TICKETS", "Поезд Минск — Брест",
                                today.plusDays(14), "Минск-Пассажирский", LocalTime.of(8, 30),
                                "Брест-Центральный", LocalTime.of(12, 15)),
                        new TicketSeed(TicketType.BOOKING, "HOUSING", "Бронь квартиры",
                                today.plusDays(14), "ул. Кирова, 15", LocalTime.of(15, 0),
                                null, null)
                )
        ));

        User boris = ensureUser("demo_boris", "boris.demo@example.com");
        seedTravel(boris, new TravelSeed(
                "Гомель и окрестности",
                today.minusDays(40),
                today.minusDays(37),
                new BigDecimal("600.00"),
                List.of("HOUSING", "FOOD", "ENTERTAINMENT"),
                List.of(
                        new ExpenseSeed("HOUSING", "Гостиница «Сож»", new BigDecimal("250.00"), today.minusDays(40)),
                        new ExpenseSeed("FOOD", "Обед в кафе", new BigDecimal("42.30"), today.minusDays(39)),
                        new ExpenseSeed("ENTERTAINMENT", "Экскурсия по городу", new BigDecimal("60.00"), today.minusDays(38))
                ),
                List.of(),
                List.of()
        ));

        User clara = ensureUser("demo_clara", "clara.demo@example.com");

        User dmitry = ensureUser("demo_dmitry", "dmitry.demo@example.com");
        seedTravel(dmitry, new TravelSeed(
                "Могилёв на день",
                today.plusDays(7),
                today.plusDays(7),
                new BigDecimal("300.00"),
                List.of("FOOD", "TICKETS"),
                List.of(
                        new ExpenseSeed("TICKETS", "Билет на поезд", new BigDecimal("80.00"), today),
                        new ExpenseSeed("FOOD", "Кофе и перекус", new BigDecimal("12.50"), today)
                ),
                List.of(),
                List.of()
        ));
        seedTravel(dmitry, new TravelSeed(
                "Витебск: искусство и прогулки",
                today.minusDays(10),
                today.minusDays(7),
                new BigDecimal("700.00"),
                List.of("HOUSING", "FOOD", "ENTERTAINMENT", "TICKETS"),
                List.of(
                        new ExpenseSeed("HOUSING", "Апартаменты в центре", new BigDecimal("320.00"), today.minusDays(10)),
                        new ExpenseSeed("TICKETS", "Билеты в художественный музей", new BigDecimal("40.00"), today.minusDays(9)),
                        new ExpenseSeed("FOOD", "Ужин у Двины", new BigDecimal("95.20"), today.minusDays(8))
                ),
                List.of(),
                List.of()
        ));

        User elena = ensureUser("demo_elena", "elena.demo@example.com");
        seedTravel(elena, new TravelSeed(
                "Гродно: выходные у Немана",
                today.plusDays(21),
                today.plusDays(23),
                new BigDecimal("900.00"),
                List.of("HOUSING", "FOOD", "ENTERTAINMENT"),
                List.of(
                        new ExpenseSeed("HOUSING", "Бронь отеля", new BigDecimal("350.00"), today),
                        new ExpenseSeed("FOOD", "Ресторан белорусской кухни", new BigDecimal("70.00"), today)
                ),
                List.of(),
                List.of()
        ));

        seedTargetUserTravelPlans(today);
        seedFeedTravelPlans(clara, today);

        log.info("Demo data is ready. Demo users use password: {}", DEMO_PASSWORD);
    }

    // ТЕСТОВЫЕ ДАННЫЕ
    private void seedTargetUserTravelPlans(LocalDate today) {
        User user = userRepository.findByUsernameIgnoreCase(TARGET_USERNAME).orElse(null);
        if (user == null) {
            log.warn("User {} not found; demo travel plans were not seeded", TARGET_USERNAME);
            return;
        }

        CreateTravelPlanRequest brestPlan = buildBrestPlan(today);
        CreateTravelPlanRequest grodnoPlan = buildGrodnoPlan(today);
        CreateTravelPlanRequest minskPlan = buildMinskPlan(today);

        boolean needsCreation = findTravelByTitle(user, brestPlan.title()) == null
                || findTravelByTitle(user, grodnoPlan.title()) == null
                || findTravelByTitle(user, minskPlan.title()) == null;
        if (!needsCreation) {
            return;
        }

        // Пароль существующего пользователя сидеру неизвестен, поэтому открываем
        // служебную сессию тем же способом, что и AuthService, и закрываем её в finally.
        String token = tokenService.generateToken();
        String authorization = "Bearer " + token;
        AuthSession session = authSessionRepository.saveAndFlush(
                new AuthSession(user, tokenService.hash(token))
        );

        try {
            ensureTravelPlan(user, authorization, brestPlan, List.of(
                    new ExpenseSeed("HOUSING", "Отель «Буг», 3 ночи", new BigDecimal("465.00"), today.minusDays(32)),
                    new ExpenseSeed("TICKETS", "Ж/д билеты Минск — Брест", new BigDecimal("154.00"), today.minusDays(32)),
                    new ExpenseSeed("FOOD", "Ужин в ресторане «Брест»", new BigDecimal("92.50"), today.minusDays(31)),
                    new ExpenseSeed("ENTERTAINMENT", "Экскурсия по Брестской крепости", new BigDecimal("60.00"), today.minusDays(31))
            ), today);

            ensureTravelPlan(user, authorization, grodnoPlan, List.of(
                    new ExpenseSeed("HOUSING", "Гостиница «Неман», 2 ночи", new BigDecimal("340.00"), today.minusDays(17)),
                    new ExpenseSeed("TICKETS", "Автобусные билеты Минск — Гродно", new BigDecimal("96.00"), today.minusDays(17)),
                    new ExpenseSeed("FOOD", "Ужин в ресторане «Неман»", new BigDecimal("74.80"), today.minusDays(16)),
                    new ExpenseSeed("ENTERTAINMENT", "Экскурсия в Старый замок", new BigDecimal("55.00"), today.minusDays(16))
            ), today);

            ensureTravelPlan(user, authorization, minskPlan, List.of(
                    new ExpenseSeed("HOUSING", "Предоплата отеля «Минск»", new BigDecimal("520.00"), today),
                    new ExpenseSeed("TICKETS", "Ж/д билеты Гомель — Минск", new BigDecimal("146.00"), today)
            ), today);
        } finally {
            authSessionRepository.delete(session);
        }
    }

    /**
     * Шесть демонстрационных публикаций ленты от отдельного пользователя demo_clara.
     * Сидер идемпотентен: существующие поездки и публикации не дублируются и не изменяются,
     * данные реальных пользователей и их избранное не затрагиваются.
     */
    private void seedFeedTravelPlans(User user, LocalDate today) {
        List<FeedPlanSeed> seeds = List.of(
                new FeedPlanSeed(buildGrodnoFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Гостиница «Неман», 2 ночи", new BigDecimal("340.00"), today.plusDays(17)),
                        new ExpenseSeed("TICKETS", "Автобусные билеты Минск — Гродно", new BigDecimal("96.00"), today.plusDays(17)),
                        new ExpenseSeed("FOOD", "Ужин в ресторане «Неман»", new BigDecimal("74.80"), today.plusDays(18)),
                        new ExpenseSeed("ENTERTAINMENT", "Экскурсия в Старый замок", new BigDecimal("55.00"), today.plusDays(18))
                )),
                new FeedPlanSeed(buildMinskFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Отель «Минск», 1 ночь", new BigDecimal("190.00"), today.plusDays(10)),
                        new ExpenseSeed("FOOD", "Ужин в «Васильках»", new BigDecimal("48.00"), today.plusDays(10)),
                        new ExpenseSeed("ENTERTAINMENT", "Билет в Национальную библиотеку", new BigDecimal("25.00"), today.plusDays(11))
                )),
                new FeedPlanSeed(buildVitebskFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Отель «Витебск», 1 ночь", new BigDecimal("240.00"), today.minusDays(12)),
                        new ExpenseSeed("TICKETS", "Ж/д билеты Минск — Витебск", new BigDecimal("126.00"), today.minusDays(12)),
                        new ExpenseSeed("FOOD", "Ужин в кафе «Витебск»", new BigDecimal("52.40"), today.minusDays(11)),
                        new ExpenseSeed("ENTERTAINMENT", "Билеты в художественный музей", new BigDecimal("36.00"), today.minusDays(11))
                )),
                new FeedPlanSeed(buildBrestFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Отель «Буг», 2 ночи", new BigDecimal("380.00"), today.minusDays(24)),
                        new ExpenseSeed("TICKETS", "Ж/д билеты Минск — Брест", new BigDecimal("154.00"), today.minusDays(24)),
                        new ExpenseSeed("FOOD", "Ужин в ресторане «Брест»", new BigDecimal("78.60"), today.minusDays(23)),
                        new ExpenseSeed("ENTERTAINMENT", "Экскурсия по Брестской крепости", new BigDecimal("55.00"), today.minusDays(23))
                )),
                new FeedPlanSeed(buildNesvizhFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Отель «Несвиж», 1 ночь", new BigDecimal("210.00"), today.minusDays(35)),
                        new ExpenseSeed("TICKETS", "Автобусные билеты Минск — Несвиж", new BigDecimal("64.00"), today.minusDays(35)),
                        new ExpenseSeed("FOOD", "Обед в корчме «Несвиж»", new BigDecimal("44.00"), today.minusDays(35)),
                        new ExpenseSeed("ENTERTAINMENT", "Экскурсия в Несвижский замок", new BigDecimal("42.00"), today.minusDays(35))
                )),
                new FeedPlanSeed(buildBelovezhFeedPlan(today), List.of(
                        new ExpenseSeed("HOUSING", "Гостевой дом «Пуща», 2 ночи", new BigDecimal("360.00"), today.minusDays(55)),
                        new ExpenseSeed("TICKETS", "Автобусные билеты Минск — Каменюки", new BigDecimal("120.00"), today.minusDays(55)),
                        new ExpenseSeed("FOOD", "Ужин в кафе «Лесное»", new BigDecimal("78.50"), today.minusDays(54)),
                        new ExpenseSeed("ENTERTAINMENT", "Входные билеты в вольеры", new BigDecimal("45.00"), today.minusDays(54))
                ))
        );

        boolean needsCreation = seeds.stream()
                .anyMatch(seed -> findTravelByTitle(user, seed.plan().title()) == null);

        if (needsCreation) {
            String token = tokenService.generateToken();
            String authorization = "Bearer " + token;
            AuthSession session = authSessionRepository.saveAndFlush(
                    new AuthSession(user, tokenService.hash(token))
            );
            try {
                for (FeedPlanSeed seed : seeds) {
                    ensureTravelPlan(user, authorization, seed.plan(), seed.expenses(), today);
                }
            } finally {
                authSessionRepository.delete(session);
            }
        }

        for (FeedPlanSeed seed : seeds) {
            Travel travel = findTravelByTitle(user, seed.plan().title());
            if (travel != null) {
                ensurePublication(user, travel);
            }
        }
    }

    private void ensurePublication(User user, Travel travel) {
        if (publicationRepository.existsByTravelId(travel.getId())) {
            return;
        }
        publicationService.createPublication(
                user.getId(),
                new CreatePublicationRequest(
                        travel.getId(),
                        travel.getTitle(),
                        null,
                        null,
                        null
                )
        );
        log.info("Published demo travel '{}' for user {}", travel.getTitle(), user.getUsername());
    }

    private Travel findTravelByTitle(User user, String title) {
        return travelRepository.findAllByUser_IdOrderByStartDateDesc(user.getId())
                .stream()
                .filter(travel -> travel.getTitle().equals(title))
                .findFirst()
                .orElse(null);
    }

    private Travel ensureTravelPlan(User user,
                                    String authorization,
                                    CreateTravelPlanRequest plan,
                                    List<ExpenseSeed> expenses,
                                    LocalDate today) {
        Travel existing = findTravelByTitle(user, plan.title());
        if (existing != null) {
            log.info("Travel plan '{}' already exists for user {}; skipping", plan.title(), user.getUsername());
            return existing;
        }

        // Сервис не разрешает создавать поездку с датой начала в прошлом,
        // поэтому сначала создаём её с теми же датами, сдвинутыми в будущее,
        // а затем в этой же транзакции возвращаем исторические даты.
        LocalDate startForCreate = plan.startDate().isBefore(today) ? today : plan.startDate();
        long durationOffset = ChronoUnit.DAYS.between(plan.startDate(), plan.endDate());
        LocalDate endForCreate = startForCreate.plusDays(durationOffset);

        CreateTravelPlanRequest createRequest = new CreateTravelPlanRequest(
                plan.title(),
                startForCreate,
                endForCreate,
                plan.budget(),
                plan.events(),
                plan.tickets()
        );

        TravelResponse created = travelPlanService.create(createRequest, authorization);

        if (!startForCreate.equals(plan.startDate()) || !endForCreate.equals(plan.endDate())) {
            travelService.update(
                    created.id(),
                    new UpdateTravelRequest(plan.title(), plan.startDate(), plan.endDate()),
                    authorization
            );
        }

        if (expenses != null && !expenses.isEmpty()) {
            seedExpenses(authorization, created.id(), expenses);
        }

        log.info("Created travel plan '{}' for user {}", plan.title(), user.getUsername());
        return travelRepository.findById(created.id())
                .orElseThrow(() -> new IllegalStateException("Created travel not found: " + created.id()));
    }

    private void seedExpenses(String authorization, Long travelId, List<ExpenseSeed> expenses) {
        for (ExpenseSeed expense : expenses) {
            expenseService.create(
                    travelId,
                    new CreateExpenseRequest(
                            categoryByCode(expense.categoryCode()).getId(),
                            expense.title(),
                            expense.amount(),
                            expense.date()
                    ),
                    authorization
            );
        }
    }

    private CreateTravelPlanRequest buildBrestPlan(LocalDate today) {
        LocalDate start = today.minusDays(32);
        LocalDate end = today.minusDays(29);

        return new CreateTravelPlanRequest(
                "Исторический Брест",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("1250.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Обзорная экскурсия по Бресту", "ул. Советская, 10", start, LocalTime.of(10, 0)),
                        new CreateEventRequest("Посещение Брестской крепости", "Брестская крепость", start.plusDays(1), LocalTime.of(9, 30)),
                        new CreateEventRequest("Прогулка по набережной Мухавца", "набережная Мухавца", start.plusDays(2), LocalTime.of(18, 0)),
                        new CreateEventRequest("Ужин в ресторане «Брест»", "ул. Советская, 64", start.plusDays(2), LocalTime.of(19, 30))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Минск — Брест",
                                start,
                                "Минск-Пассажирский",
                                LocalTime.of(7, 30),
                                "Брест-Центральный",
                                LocalTime.of(11, 10)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Буг»",
                                start,
                                "ул. Ленина, 2",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Брест — Минск",
                                end,
                                "Брест-Центральный",
                                LocalTime.of(16, 20),
                                "Минск-Пассажирский",
                                LocalTime.of(20, 5)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildGrodnoPlan(LocalDate today) {
        LocalDate start = today.minusDays(17);
        LocalDate end = today.minusDays(15);

        return new CreateTravelPlanRequest(
                "Выходные в Гродно",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("900.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Прогулка по Старому городу", "ул. Советская, 2", start, LocalTime.of(15, 0)),
                        new CreateEventRequest("Экскурсия в Старый замок", "ул. Замковая, 22", start.plusDays(1), LocalTime.of(11, 0)),
                        new CreateEventRequest("Прогулка по берегу Немана", "набережная Немана", start.plusDays(1), LocalTime.of(17, 30)),
                        new CreateEventRequest("Ужин в ресторане «Неман»", "ул. Мостовая, 35", start.plusDays(1), LocalTime.of(19, 0)),
                        new CreateEventRequest("Костел Святого Франциска Ксаверия", "пл. Советская, 4", end, LocalTime.of(10, 30))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Минск — Гродно",
                                start,
                                "Автовокзал «Центральный»",
                                LocalTime.of(8, 0),
                                "Автовокзал Гродно",
                                LocalTime.of(12, 30)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Гостиница «Неман»",
                                start,
                                "ул. Мостовая, 35",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Гродно — Минск",
                                end,
                                "Автовокзал Гродно",
                                LocalTime.of(17, 0),
                                "Автовокзал «Центральный»",
                                LocalTime.of(21, 20)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildMinskPlan(LocalDate today) {
        LocalDate start = today.plusDays(5);
        LocalDate end = today.plusDays(8);

        return new CreateTravelPlanRequest(
                "Отдых в Минске",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("1500.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Прогулка по Верхнему городу", "пл. Свободы, 2", start, LocalTime.of(15, 0)),
                        new CreateEventRequest("Экскурсия в художественный музей", "ул. Ленина, 20", start.plusDays(1), LocalTime.of(11, 0)),
                        new CreateEventRequest("Посещение Национальной библиотеки", "пр. Независимости, 116", start.plusDays(2), LocalTime.of(12, 0)),
                        new CreateEventRequest("Ужин в ресторане «Васильки»", "пр. Независимости, 16", start.plusDays(2), LocalTime.of(19, 0)),
                        new CreateEventRequest("Прогулка по Троицкому предместью", "ул. Богдановича, 15", end, LocalTime.of(11, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Гомель — Минск",
                                start,
                                "Гомель-Пассажирский",
                                LocalTime.of(7, 10),
                                "Минск-Пассажирский",
                                LocalTime.of(10, 45)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Минск»",
                                start,
                                "пр. Независимости, 11",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Минск — Гомель",
                                end,
                                "Минск-Пассажирский",
                                LocalTime.of(17, 30),
                                "Гомель-Пассажирский",
                                LocalTime.of(21, 5)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildBelovezhFeedPlan(LocalDate today) {
        LocalDate start = today.minusDays(55);
        LocalDate end = today.minusDays(53);

        return new CreateTravelPlanRequest(
                "Беловежская пуща",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("1050.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Экскурсия по Беловежской пуще", "Беловежская пуща, Каменюки", start, LocalTime.of(10, 0)),
                        new CreateEventRequest("Вольеры с зубрами", "Беловежская пуща, вольеры", start.plusDays(1), LocalTime.of(11, 30)),
                        new CreateEventRequest("Музей природы", "Каменюки, 2", start.plusDays(1), LocalTime.of(15, 0)),
                        new CreateEventRequest("Прогулка по экотропе", "экотропа «Дудки»", end, LocalTime.of(10, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Минск — Каменюки",
                                start,
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(7, 30),
                                "Каменюки, остановка",
                                LocalTime.of(11, 0)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Гостевой дом «Пуща»",
                                start,
                                "Каменюки, Лесная, 4",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Каменюки — Минск",
                                end,
                                "Каменюки, остановка",
                                LocalTime.of(16, 0),
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(19, 30)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildNesvizhFeedPlan(LocalDate today) {
        LocalDate start = today.minusDays(35);
        LocalDate end = today.minusDays(34);

        return new CreateTravelPlanRequest(
                "Удивительный Несвиж",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("780.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Экскурсия в Несвижский замок", "ул. Замковая, 2", start, LocalTime.of(11, 0)),
                        new CreateEventRequest("Прогулка по Старому парку", "парк Радзивиллов", start, LocalTime.of(15, 30)),
                        new CreateEventRequest("Костёл Божьего Тела", "ул. Мицкевича, 5", end, LocalTime.of(10, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Минск — Несвиж",
                                start,
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(8, 0),
                                "Автовокзал Несвижа",
                                LocalTime.of(10, 10)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Несвиж»",
                                start,
                                "ул. Ленинская, 10",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Несвиж — Минск",
                                end,
                                "Автовокзал Несвижа",
                                LocalTime.of(17, 0),
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(19, 20)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildBrestFeedPlan(LocalDate today) {
        LocalDate start = today.minusDays(24);
        LocalDate end = today.minusDays(22);

        return new CreateTravelPlanRequest(
                "Как не заскучать в Бресте",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("1120.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Обзорная прогулка по Бресту", "ул. Советская, 10", start, LocalTime.of(10, 0)),
                        new CreateEventRequest("Брестская крепость", "Брестская крепость", start.plusDays(1), LocalTime.of(9, 30)),
                        new CreateEventRequest("Набережная Мухавца", "набережная Мухавца", start.plusDays(1), LocalTime.of(18, 0)),
                        new CreateEventRequest("Ужин на Советской", "ул. Советская, 64", start.plusDays(1), LocalTime.of(19, 30)),
                        new CreateEventRequest("Музей железнодорожной техники", "ул. Машерова, 15", end, LocalTime.of(11, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Минск — Брест",
                                start,
                                "Минск-Пассажирский",
                                LocalTime.of(7, 30),
                                "Брест-Центральный",
                                LocalTime.of(11, 10)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Буг»",
                                start,
                                "ул. Ленина, 2",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Брест — Минск",
                                end,
                                "Брест-Центральный",
                                LocalTime.of(17, 0),
                                "Минск-Пассажирский",
                                LocalTime.of(20, 40)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildVitebskFeedPlan(LocalDate today) {
        LocalDate start = today.minusDays(12);
        LocalDate end = today.minusDays(11);

        return new CreateTravelPlanRequest(
                "Идеальный тур по Витебску",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("860.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Прогулка по улице Суворова", "ул. Суворова", start, LocalTime.of(12, 0)),
                        new CreateEventRequest("Усадьба Репина «Здравнёво»", "Здравнёво", start, LocalTime.of(15, 0)),
                        new CreateEventRequest("Художественный музей", "ул. Ленина, 32", end, LocalTime.of(11, 0)),
                        new CreateEventRequest("Концерт в филармонии", "Московский проспект, 18", end, LocalTime.of(18, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Минск — Витебск",
                                start,
                                "Минск-Пассажирский",
                                LocalTime.of(7, 20),
                                "Витебск-Пассажирский",
                                LocalTime.of(11, 0)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Витебск»",
                                start,
                                "ул. Замковая, 5",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Витебск — Минск",
                                end,
                                "Витебск-Пассажирский",
                                LocalTime.of(18, 0),
                                "Минск-Пассажирский",
                                LocalTime.of(21, 30)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildMinskFeedPlan(LocalDate today) {
        LocalDate start = today.plusDays(10);
        LocalDate end = today.plusDays(11);

        return new CreateTravelPlanRequest(
                "Прогулка по столице",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("640.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Обзорная экскурсия по Минску", "пл. Свободы, 2", start, LocalTime.of(10, 0)),
                        new CreateEventRequest("Национальная библиотека", "пр. Независимости, 116", start, LocalTime.of(13, 0)),
                        new CreateEventRequest("Троицкое предместье", "ул. Богдановича, 15", start, LocalTime.of(18, 0)),
                        new CreateEventRequest("Ужин в «Васильках»", "пр. Независимости, 16", end, LocalTime.of(19, 0))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Гомель — Минск",
                                start,
                                "Гомель-Пассажирский",
                                LocalTime.of(7, 10),
                                "Минск-Пассажирский",
                                LocalTime.of(10, 45)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Отель «Минск»",
                                start,
                                "пр. Независимости, 11",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Поезд Минск — Гомель",
                                end,
                                "Минск-Пассажирский",
                                LocalTime.of(18, 30),
                                "Гомель-Пассажирский",
                                LocalTime.of(22, 0)
                        )
                )
        );
    }

    private CreateTravelPlanRequest buildGrodnoFeedPlan(LocalDate today) {
        LocalDate start = today.plusDays(17);
        LocalDate end = today.plusDays(19);

        return new CreateTravelPlanRequest(
                "Выходные в Гродно",
                start,
                end,
                new CreateTravelPlanBudgetRequest(
                        new BigDecimal("950.00"),
                        "BYN",
                        categoryIds("HOUSING", "FOOD", "TICKETS", "ENTERTAINMENT")
                ),
                List.of(
                        new CreateEventRequest("Прогулка по Старому городу", "ул. Советская, 2", start, LocalTime.of(15, 0)),
                        new CreateEventRequest("Экскурсия в Старый замок", "ул. Замковая, 22", start.plusDays(1), LocalTime.of(11, 0)),
                        new CreateEventRequest("Прогулка по берегу Немана", "набережная Немана", start.plusDays(1), LocalTime.of(17, 0)),
                        new CreateEventRequest("Ужин в ресторане «Неман»", "ул. Мостовая, 35", start.plusDays(1), LocalTime.of(19, 0)),
                        new CreateEventRequest("Костёл Святого Франциска", "пл. Советская, 4", end, LocalTime.of(10, 30))
                ),
                List.of(
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Минск — Гродно",
                                start,
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(8, 0),
                                "Автовокзал Гродно",
                                LocalTime.of(12, 30)
                        ),
                        new CreateTicketRequest(
                                TicketType.BOOKING,
                                categoryByCode("HOUSING").getId(),
                                "Гостиница «Неман»",
                                start,
                                "ул. Мостовая, 35",
                                LocalTime.of(14, 0),
                                null,
                                null
                        ),
                        new CreateTicketRequest(
                                TicketType.TRANSPORT_TICKET,
                                categoryByCode("TICKETS").getId(),
                                "Автобус Гродно — Минск",
                                end,
                                "Автовокзал Гродно",
                                LocalTime.of(17, 0),
                                "Автовокзал «Центральный», Минск",
                                LocalTime.of(21, 20)
                        )
                )
        );
    }

    private List<Integer> categoryIds(String... codes) {
        return List.of(codes).stream()
                .map(code -> categoryByCode(code).getId())
                .toList();
    }

    private User ensureUser(String username, String contact) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> {
                    User user = new User(
                            username,
                            contact,
                            passwordEncoder.encode(DEMO_PASSWORD),
                            null
                    );
                    User saved = userRepository.save(user);
                    log.info("Created demo user: {}", username);
                    return saved;
                });
    }

    private void seedTravel(User user, TravelSeed seed) {
        Travel existing = travelRepository.findAllByUser_IdOrderByStartDateDesc(user.getId())
                .stream()
                .filter(travel -> travel.getTitle().equals(seed.title()))
                .findFirst()
                .orElse(null);

        Travel travel = existing != null ? existing : createTravel(user, seed);

        seedEvents(travel, seed.events());
        seedTickets(travel, seed.tickets());
    }

    private Travel createTravel(User user, TravelSeed seed) {
        Travel travel = travelRepository.save(new Travel(
                user,
                seed.title(),
                seed.startDate(),
                seed.endDate()
        ));

        budgetRepository.save(new Budget(travel, seed.totalAmount(), "BYN"));

        List<BudgetCategory> categories = seed.categoryCodes()
                .stream()
                .map(this::categoryByCode)
                .toList();
        travelBudgetCategoryRepository.saveAll(
                categories.stream()
                        .map(category -> new TravelBudgetCategory(travel, category))
                        .toList()
        );

        expenseRepository.saveAll(
                seed.expenses()
                        .stream()
                        .map(expense -> new Expense(
                                travel,
                                categoryByCode(expense.categoryCode()),
                                expense.title(),
                                expense.amount(),
                                expense.date()
                        ))
                        .toList()
        );

        log.info("Created demo travel '{}' for user {}", seed.title(), user.getUsername());
        return travel;
    }

    private void seedEvents(Travel travel, List<EventSeed> events) {
        if (events.isEmpty()) {
            return;
        }
        if (!eventRepository.findAllByTravel_IdOrderByEventDateAscEventTimeAscIdAsc(travel.getId()).isEmpty()) {
            return;
        }

        eventRepository.saveAll(
                events.stream()
                        .map(seed -> new Event(
                                travel,
                                seed.title(),
                                seed.address(),
                                seed.date(),
                                seed.time()
                        ))
                        .toList()
        );
        log.info("Created demo events for travel '{}'", travel.getTitle());
    }

    private void seedTickets(Travel travel, List<TicketSeed> tickets) {
        if (tickets.isEmpty()) {
            return;
        }
        if (!ticketRepository.findAllByTravel_IdOrderByTicketDateAscFromTimeAscIdAsc(travel.getId()).isEmpty()) {
            return;
        }

        ticketRepository.saveAll(
                tickets.stream()
                        .map(seed -> new Ticket(
                                travel,
                                categoryByCode(seed.categoryCode()),
                                seed.type(),
                                seed.title(),
                                seed.date(),
                                seed.fromAddress(),
                                seed.fromTime(),
                                seed.toAddress(),
                                seed.toTime()
                        ))
                        .toList()
        );
        log.info("Created demo tickets for travel '{}'", travel.getTitle());
    }

    private BudgetCategory categoryByCode(String code) {
        return budgetCategoryRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new IllegalStateException("Unknown demo budget category: " + code));
    }

    private record FeedPlanSeed(
            CreateTravelPlanRequest plan,
            List<ExpenseSeed> expenses
    ) {
    }

    private record TravelSeed(
            String title,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal totalAmount,
            List<String> categoryCodes,
            List<ExpenseSeed> expenses,
            List<EventSeed> events,
            List<TicketSeed> tickets
    ) {
    }

    private record ExpenseSeed(
            String categoryCode,
            String title,
            BigDecimal amount,
            LocalDate date
    ) {
    }

    private record EventSeed(
            String title,
            String address,
            LocalDate date,
            LocalTime time
    ) {
    }

    private record TicketSeed(
            TicketType type,
            String categoryCode,
            String title,
            LocalDate date,
            String fromAddress,
            LocalTime fromTime,
            String toAddress,
            LocalTime toTime
    ) {
    }
}
