package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.TravelListItemResponse;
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

    private long durationDays(Travel travel) {
        return ChronoUnit.DAYS.between(travel.getStartDate(), travel.getEndDate()) + 1;
    }
}
