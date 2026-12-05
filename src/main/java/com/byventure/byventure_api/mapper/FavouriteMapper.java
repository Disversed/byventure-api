package com.byventure.byventure_api.mapper;

import com.byventure.byventure_api.dto.response.FavouriteResponse;
import com.byventure.byventure_api.entity.Favourite;
import org.springframework.stereotype.Component;

@Component
public class FavouriteMapper {

    public FavouriteResponse toResponse(Favourite favourite) {
        return new FavouriteResponse(
                favourite.getId().getUserId(),
                favourite.getId().getPublicationId(),
                favourite.getAddedAt()
        );
    }
}
