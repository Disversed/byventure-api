package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.entity.Archived;
import org.springframework.stereotype.Component;

@Component
public class ArchivedMapper {

    public ArchivedResponse toResponse(Archived archived) {
        return new ArchivedResponse(
                archived.getId().getUserId(),
                archived.getId().getTravelId(),
                archived.getArchivedAt()
        );
    }
}
