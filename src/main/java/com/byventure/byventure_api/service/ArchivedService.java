package com.byventure.byventure_api.service;

import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.mapper.ArchivedMapper;
import com.byventure.byventure_api.repository.ArchivedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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

    @Transactional(readOnly = true)
    public List<ArchivedResponse> getUserArchived(UUID userId) {
        return archivedRepository.findAllByUserId(userId)
                .stream()
                .map(archivedMapper::toResponse)
                .toList();
    }
}
