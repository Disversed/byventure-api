package com.byventure.byventure_api.service;

import com.byventure.byventure_api.entity.Budget;
import com.byventure.byventure_api.entity.BudgetCategory;
import com.byventure.byventure_api.entity.Event;
import com.byventure.byventure_api.entity.Expense;
import com.byventure.byventure_api.entity.Ticket;
import com.byventure.byventure_api.entity.TicketType;
import com.byventure.byventure_api.entity.Travel;
import com.byventure.byventure_api.entity.TravelBudgetCategory;
import com.byventure.byventure_api.entity.User;
import com.byventure.byventure_api.repository.BudgetCategoryRepository;
import com.byventure.byventure_api.repository.BudgetRepository;
import com.byventure.byventure_api.repository.EventRepository;
import com.byventure.byventure_api.repository.ExpenseRepository;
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

    private final UserRepository userRepository;
    private final TravelRepository travelRepository;
    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final TravelBudgetCategoryRepository travelBudgetCategoryRepository;
    private final ExpenseRepository expenseRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          TravelRepository travelRepository,
                          BudgetRepository budgetRepository,
                          BudgetCategoryRepository budgetCategoryRepository,
                          TravelBudgetCategoryRepository travelBudgetCategoryRepository,
                          ExpenseRepository expenseRepository,
                          EventRepository eventRepository,
                          TicketRepository ticketRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.travelRepository = travelRepository;
        this.budgetRepository = budgetRepository;
        this.budgetCategoryRepository = budgetCategoryRepository;
        this.travelBudgetCategoryRepository = travelBudgetCategoryRepository;
        this.expenseRepository = expenseRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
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

        ensureUser("demo_clara", "clara.demo@example.com");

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

        log.info("Demo data is ready. Demo users use password: {}", DEMO_PASSWORD);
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
