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

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateReadDeleteAndRepublishWithRussianCaption() throws Exception {
        JsonNode ownerAuth = register("publication_owner", "publication_owner@example.com");
        String ownerToken = ownerAuth.path("token").asText();
        long ownerId = ownerAuth.path("user").path("id").asLong();
        String ownerAuthorization = bearer(ownerToken);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(1);

        MvcResult travelResult = mockMvc.perform(post("/api/v1/travels")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of(
                                "title", "Исторический Брест",
                                "startDate", startDate.toString(),
                                "endDate", endDate.toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long travelId = readJson(travelResult).path("id").asLong();

        mockMvc.perform(post("/api/v1/archived")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of("travelId", travelId))))
                .andExpect(status().isCreated());

        String caption = "Незабываемые выходные в Бресте!\n"
                + "Посетили крепость, прогулялись по историческому центру — и попробовали местную кухню.";

        MvcResult publicationResult = mockMvc.perform(post("/api/v1/publications")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of(
                                "travelId", travelId,
                                "title", "Исторический Брест",
                                "description", caption
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode publication = readJson(publicationResult);
        long publicationId = publication.path("id").asLong();
        assertThat(publicationId).isPositive();
        assertThat(publication.path("userId").asLong()).isEqualTo(ownerId);
        assertThat(publication.path("travelId").asLong()).isEqualTo(travelId);
        assertThat(publication.path("description").asText()).isEqualTo(caption);

        JsonNode userPublications = readJson(mockMvc.perform(get("/api/v1/publications/user/{userId}", ownerId))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(userPublications.size()).isEqualTo(1);
        assertThat(userPublications.get(0).path("description").asText()).isEqualTo(caption);
        assertThat(userPublications.get(0).path("travelId").asLong()).isEqualTo(travelId);

        JsonNode loadedPublication = readJson(mockMvc.perform(get("/api/v1/publications/{id}", publicationId))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(loadedPublication.path("description").asText()).isEqualTo(caption);

        JsonNode otherAuth = register("publication_other", "publication_other@example.com");
        String otherAuthorization = bearer(otherAuth.path("token").asText());

        mockMvc.perform(post("/api/v1/favourites")
                        .header(HttpHeaders.AUTHORIZATION, otherAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of("publicationId", publicationId))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/publications/{id}", publicationId)
                        .header(HttpHeaders.AUTHORIZATION, otherAuthorization))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/publications/{id}", publicationId))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/publications/{id}", publicationId)
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/publications/{id}", publicationId))
                .andExpect(status().isNotFound());

        JsonNode publicationsAfterDelete = readJson(mockMvc.perform(
                        get("/api/v1/publications/user/{userId}", ownerId))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(publicationsAfterDelete.size()).isZero();

        JsonNode otherFavourites = readJson(mockMvc.perform(
                        get("/api/v1/favourites/user/{userId}", otherAuth.path("user").path("id").asLong())
                                .header(HttpHeaders.AUTHORIZATION, otherAuthorization))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(otherFavourites.size()).isZero();

        mockMvc.perform(get("/api/v1/travels/{travelId}", travelId)
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization))
                .andExpect(status().isOk());

        JsonNode archived = readJson(mockMvc.perform(
                        get("/api/v1/archived/user/{userId}", ownerId)
                                .header(HttpHeaders.AUTHORIZATION, ownerAuthorization))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(containsTravelId(archived, travelId)).isTrue();

        MvcResult republishedResult = mockMvc.perform(post("/api/v1/publications")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of(
                                "travelId", travelId,
                                "title", "Исторический Брест",
                                "description", "Повторная публикация"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long republishedId = readJson(republishedResult).path("id").asLong();
        assertThat(republishedId).isPositive().isNotEqualTo(publicationId);

        JsonNode publicationsAfterRepublish = readJson(mockMvc.perform(
                        get("/api/v1/publications/user/{userId}", ownerId))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(publicationsAfterRepublish.size()).isEqualTo(1);
        assertThat(publicationsAfterRepublish.get(0).path("id").asLong()).isEqualTo(republishedId);
        assertThat(publicationsAfterRepublish.get(0).path("travelId").asLong()).isEqualTo(travelId);

        List<JsonNode> feedItems = listOf(readJson(mockMvc.perform(get("/api/v1/publications")
                        .header(HttpHeaders.AUTHORIZATION, ownerAuthorization)
                        .param("page", "0")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andReturn()).path("items"));
        assertThat(feedItems.stream().noneMatch(item -> item.path("travelId").asLong() == travelId))
                .isTrue();
    }

    private JsonNode register(String username, String contact) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .content(json(Map.of(
                                "username", username,
                                "contact", contact,
                                "password", "Password1!"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return readJson(result);
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private JsonNode readJson(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private boolean containsTravelId(JsonNode archived, long travelId) {
        for (JsonNode item : listOf(archived)) {
            if (item.path("travelId").asLong() == travelId) {
                return true;
            }
        }
        return false;
    }

    private List<JsonNode> listOf(JsonNode array) {
        java.util.ArrayList<JsonNode> result = new java.util.ArrayList<>();
        if (array != null && array.isArray()) {
            array.forEach(result::add);
        }
        return result;
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
