
package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateArchivedRequest;
import com.byventure.byventure_api.dto.response.ArchivedResponse;
import com.byventure.byventure_api.service.ArchivedService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/archived")
public class ArchivedController {

    private final ArchivedService archivedService;

    public ArchivedController(ArchivedService archivedService) {
        this.archivedService = archivedService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArchivedResponse createArchived(
            @Valid @RequestBody CreateArchivedRequest request) {
        return archivedService.createArchived(request);
    }

    @GetMapping("/user/{userId}")
    public List<ArchivedResponse> getUserArchived(
            @PathVariable Long userId) {
        return archivedService.getUserArchived(userId);
    }
}
