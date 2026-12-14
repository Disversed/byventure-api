package com.byventure.byventure_api;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TravelApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateTravelBudgetAndExpenseAndProtectOwnership() throws Exception {
        String token = register("travel_owner", "travel_owner@example.com");
        String authorization = bearer(token);

        JsonNode categories = getJson("/api/v1/budget-categories", authorization);
        int foodId = categoryIdByCode(categories, "FOOD");
        int housingId = categoryIdByCode(categories, "HOUSING");

        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(2);

        MvcResult createTravelResult = mockMvc.perform(post("/api/v1/travels")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Test trip",
                                "startDate", startDate.toString(),
                                "endDate", endDate.toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode createdTravel = objectMapper.readTree(
                createTravelResult.getResponse().getContentAsString()
        );
        long travelId = createdTravel.path("id").asLong();
        assertThat(travelId).isPositive();

        String budgetBody = objectMapper.writeValueAsString(Map.of(
                "totalAmount", new BigDecimal("1000.00"),
                "currency", "BYN",
                "categoryIds", List.of(foodId, housingId)
        ));

        MvcResult budgetResult = mockMvc.perform(put("/api/v1/travels/{travelId}/budget", travelId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode budget = objectMapper.readTree(budgetResult.getResponse().getContentAsString());
        assertThat(budget.path("totalAmount").decimalValue()).isEqualByComparingTo("1000.00");
        assertThat(budget.path("spentAmount").decimalValue()).isEqualByComparingTo("0.00");
        assertThat(budget.path("categories").size()).isEqualTo(2);

        String expenseBody = objectMapper.writeValueAsString(Map.of(
                "categoryId", foodId,
                "title", "Lunch",
                "amount", new BigDecimal("25.50"),
                "expenseDate", startDate.toString()
        ));

        mockMvc.perform(post("/api/v1/travels/{travelId}/expenses", travelId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseBody))
                .andExpect(status().isCreated());

        JsonNode travel = getJson("/api/v1/travels/" + travelId, authorization);
        assertThat(travel.path("budget").path("spentAmount").decimalValue())
                .isEqualByComparingTo("25.50");
        assertThat(travel.path("budget").path("remainingAmount").decimalValue())
                .isEqualByComparingTo("974.50");

        JsonNode expenses = getJson("/api/v1/travels/" + travelId + "/expenses", authorization);
        assertThat(expenses.size()).isEqualTo(1);
        assertThat(expenses.get(0).path("title").asText()).isEqualTo("Lunch");

        String budgetWithoutFood = objectMapper.writeValueAsString(Map.of(
                "totalAmount", new BigDecimal("1000.00"),
                "currency", "BYN",
                "categoryIds", List.of(housingId)
        ));
        mockMvc.perform(put("/api/v1/travels/{travelId}/budget", travelId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(budgetWithoutFood))
                .andExpect(status().isConflict());

        String otherToken = register("travel_other", "travel_other@example.com");
        mockMvc.perform(get("/api/v1/travels/{travelId}", travelId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
                .andExpect(status().isNotFound());

        JsonNode travels = getJson("/api/v1/travels", authorization);
        assertThat(travels.size()).isEqualTo(1);
        assertThat(travels.get(0).path("id").asLong()).isEqualTo(travelId);

        JsonNode currentTravel = getJson("/api/v1/travels/current", authorization);
        assertThat(currentTravel.path("id").asLong()).isEqualTo(travelId);

        mockMvc.perform(delete("/api/v1/travels/{travelId}", travelId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/travels/{travelId}", travelId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectTravelRequestsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/travels"))
                .andExpect(status().isUnauthorized());
    }

    private String register(String username, String contact) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "contact", contact,
                                "password", "Password1!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("token")
                .asText();
    }

    private JsonNode getJson(String path, String authorization) throws Exception {
        MvcResult result = mockMvc.perform(get(path)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private int categoryIdByCode(JsonNode categories, String code) {
        for (JsonNode category : categories) {
            if (code.equals(category.path("code").asText())) {
                return category.path("id").asInt();
            }
        }
        throw new AssertionError("Category not found: " + code);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
