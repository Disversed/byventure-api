package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.service.PublicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/publications")
public class PublicationController {

    private final PublicationService publicationService;

    public PublicationController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @GetMapping("/user/{userId}")
    public List<PublicationResponse> getUserPublications(
            @PathVariable UUID userId) {
        return publicationService.getUserPublications(userId);
    }
}
