package com.byventure.byventure_api.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Временный мост к модулю travels.
 * <p>В этой ветке ещё нет сущности {@code Travel} — она появится после мержа
 * ветки с поездками. Пока проверяем владельца поездки прямым запросом,
 * чтобы не дублировать чужую сущность и не создавать конфликты при мерже.
 * <p>После мержа этот класс можно заменить на {@code TravelRepository}.
 */
@Repository
public class TravelOwnershipRepository {

    private final JdbcTemplate jdbcTemplate;

    public TravelOwnershipRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByIdAndUserId(Long travelId, Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM travels WHERE id = ? AND user_id = ?",
                Integer.class,
                travelId,
                userId
        );
        return count != null && count > 0;
    }
}
