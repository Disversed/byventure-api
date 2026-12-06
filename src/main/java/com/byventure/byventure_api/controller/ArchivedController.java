package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.service.ArchivedService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/archived")
public class ArchivedController {

    private final ArchivedService archivedService;

    public ArchivedController(ArchivedService archivedService) {
        this.archivedService = archivedService;
    }

    @GetMapping("/user/{userId}")
    public List<ArchivedResponse> getUserArchived(
            @PathVariable UUID userId) {
        return archivedService.getUserArchived(userId);
    }
}
