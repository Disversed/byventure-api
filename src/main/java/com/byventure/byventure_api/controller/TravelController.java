package com.byventure.byventure_api.controller;

import com.byventure.byventure_api.dto.request.CreateTravelPlanRequest;
import com.byventure.byventure_api.dto.request.CreateTravelRequest;
import com.byventure.byventure_api.dto.request.UpdateTravelRequest;
import com.byventure.byventure_api.dto.response.TravelListItemResponse;
import com.byventure.byventure_api.dto.response.TravelResponse;
import com.byventure.byventure_api.service.TravelPlanService;
import com.byventure.byventure_api.service.TravelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/travels")
public class TravelController {

    private final TravelService travelService;
    private final TravelPlanService travelPlanService;

    public TravelController(TravelService travelService, TravelPlanService travelPlanService) {
        this.travelService = travelService;
        this.travelPlanService = travelPlanService;
    }

    @GetMapping
    public List<TravelListItemResponse> list(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return travelService.list(authorizationHeader);
    }

    @GetMapping("/current")
    public TravelResponse current(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return travelService.current(authorizationHeader);
    }

    @GetMapping("/{travelId}")
    public TravelResponse get(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return travelService.get(travelId, authorizationHeader);
    }

    @PostMapping
    public ResponseEntity<TravelResponse> create(
            @Valid @RequestBody CreateTravelRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(travelService.create(request, authorizationHeader));
    }

    @PostMapping("/with-plan")
    public ResponseEntity<TravelResponse> createWithPlan(
            @Valid @RequestBody CreateTravelPlanRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(travelPlanService.create(request, authorizationHeader));
    }

    @PutMapping("/{travelId}")
    public TravelResponse update(
            @PathVariable("travelId") Long travelId,
            @Valid @RequestBody UpdateTravelRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        return travelService.update(travelId, request, authorizationHeader);
    }

    @DeleteMapping("/{travelId}")
    public ResponseEntity<Void> delete(
            @PathVariable("travelId") Long travelId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        travelService.delete(travelId, authorizationHeader);
        return ResponseEntity.noContent().build();
    }
}
