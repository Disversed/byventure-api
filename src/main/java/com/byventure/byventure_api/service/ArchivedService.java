
package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.request.CreateArchivedRequest;
import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.entity.Archived;
import com.byventure.byventure_api.entity.ArchivedId;
import com.byventure.byventure_api.mapper.ArchivedMapper;
import com.byventure.byventure_api.repository.ArchivedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ArchivedService {

    private final ArchivedRepository archivedRepository;
    private final ArchivedMapper archivedMapper;

    public ArchivedService(
            ArchivedRepository archivedRepository,
            ArchivedMapper archivedMapper) {
        this.archivedRepository = archivedRepository;
        this.archivedMapper = archivedMapper;
    }

    @Transactional
    public ArchivedResponse createArchived(CreateArchivedRequest request) {
        ArchivedId id = new ArchivedId(
                request.userId(),
                request.travelId()
        );

        Archived archived = new Archived(id, OffsetDateTime.now());

        Archived saved = archivedRepository.save(archived);

        return archivedMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ArchivedResponse> getUserArchived(Long userId) {
        return archivedRepository.findAllByUserId(userId)
                .stream()
                .map(archivedMapper::toResponse)
                .toList();
    }
}
