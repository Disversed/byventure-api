package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.BudgetResponse;
import com.byventure.byventure_api.dto.response.TravelListItemResponse;
import com.byventure.byventure_api.dto.response.TravelResponse;
import com.byventure.byventure_api.entity.Travel;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

@Component
public class TravelMapper {

    public TravelListItemResponse toListItem(Travel travel) {
        return new TravelListItemResponse(
                travel.getId(),
                travel.getTitle(),
                travel.getStartDate(),
                travel.getEndDate(),
                durationDays(travel),
                travel.getCreatedAt(),
                travel.getUpdatedAt()
        );
    }

    public TravelResponse toResponse(Travel travel, BudgetResponse budget) {
        return new TravelResponse(
                travel.getId(),
                travel.getTitle(),
                travel.getStartDate(),
                travel.getEndDate(),
                durationDays(travel),
                travel.getCreatedAt(),
                travel.getUpdatedAt(),
                budget
        );
    }

    private long durationDays(Travel travel) {
        return ChronoUnit.DAYS.between(travel.getStartDate(), travel.getEndDate()) + 1;
    }
}
