package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateArchivedRequest;
import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.entity.Archived;
import com.byventure.byventure_api.entity.ArchivedId;
import com.byventure.byventure_api.exception.ApiException;
import com.byventure.byventure_api.mapper.ArchivedMapper;
import com.byventure.byventure_api.repository.ArchivedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ArchivedService {

    private final ArchivedRepository archivedRepository;
    private final ArchivedMapper archivedMapper;
    private final TravelAccessService travelAccessService;

    public ArchivedService(
            ArchivedRepository archivedRepository,
            ArchivedMapper archivedMapper,
            TravelAccessService travelAccessService) {
        this.archivedRepository = archivedRepository;
        this.archivedMapper = archivedMapper;
        this.travelAccessService = travelAccessService;
    }

    @Transactional
    public ArchivedResponse createArchived(Long userId, CreateArchivedRequest request) {
        travelAccessService.requireOwnedTravel(request.travelId(), userId);

        ArchivedId id = new ArchivedId(userId, request.travelId());
        if (archivedRepository.existsById(id)) {
            throw ApiException.conflict(
                    "TRAVEL_ALREADY_ARCHIVED",
                    "Поездка уже находится в архиве"
            );
        }

        Archived archived = new Archived(id, OffsetDateTime.now());
        Archived saved = archivedRepository.save(archived);

        return archivedMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ArchivedResponse> getUserArchived(Long currentUserId, Long requestedUserId) {
        requireSameUser(currentUserId, requestedUserId);

        return archivedRepository.findAllByUserId(currentUserId)
                .stream()
                .map(archivedMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteArchived(Long userId, Long travelId) {
        Archived archived = archivedRepository.findById(new ArchivedId(userId, travelId))
                .orElseThrow(() -> ApiException.notFound(
                        "ARCHIVED_TRAVEL_NOT_FOUND",
                        "Поездка не найдена в архиве"
                ));

        archivedRepository.delete(archived);
    }

    private void requireSameUser(Long currentUserId, Long requestedUserId) {
        if (!Objects.equals(currentUserId, requestedUserId)) {
            throw ApiException.forbidden("Нет доступа к архиву другого пользователя");
        }
    }
}
