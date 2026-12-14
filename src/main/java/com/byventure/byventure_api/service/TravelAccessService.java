package com.byventure.byventure_api.service;

import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.repository.TravelOwnershipRepository;
import org.springframework.stereotype.Service;

/**
 * Проверка, что поездка существует и принадлежит текущему пользователю.
 * Чужая поездка трактуется как несуществующая (404), чтобы не раскрывать
 * наличие чужих данных.
 */
@Service
public class TravelAccessService {

    private final TravelOwnershipRepository travelOwnershipRepository;

    public TravelAccessService(TravelOwnershipRepository travelOwnershipRepository) {
        this.travelOwnershipRepository = travelOwnershipRepository;
    }

    public void requireOwnedTravel(Long travelId, Long userId) {
        if (!travelOwnershipRepository.existsByIdAndUserId(travelId, userId)) {
            throw ApiException.notFound("TRAVEL_NOT_FOUND", "Поездка не найдена");
        }
    }
}
