
package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreatePublicationRequest;
import com.byventure.byventure_api.dto.response.PublicationResponse;
import com.byventure.byventure_api.service.PublicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/publications")
public class PublicationController {

    private final PublicationService publicationService;

    public PublicationController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationResponse createPublication(
            @Valid @RequestBody CreatePublicationRequest request) {
        return publicationService.createPublication(request);
    }

    @GetMapping("/user/{userId}")
    public List<PublicationResponse> getUserPublications(
            @PathVariable Long userId) {
        return publicationService.getUserPublications(userId);
    }
}
