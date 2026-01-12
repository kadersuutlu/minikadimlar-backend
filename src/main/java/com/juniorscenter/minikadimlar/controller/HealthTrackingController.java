package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.HealthTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.healthTracking.CreateHealthTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking.HealthTrackingResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health-tracking")
public class HealthTrackingController {
    private final HealthTrackingService healthTrackingService;

    public HealthTrackingController(HealthTrackingService healthTrackingService) {
        this.healthTrackingService = healthTrackingService;
    }

    @PostMapping
    public ResponseEntity<HealthTrackingResponse> create(@RequestBody CreateHealthTrackingRequest request) {
        HealthTrackingResponse response = healthTrackingService.createHealthRecord(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<List<HealthTrackingResponse>> getByBaby(@PathVariable Long babyId) {
        List<HealthTrackingResponse> response = healthTrackingService.getHealthRecordsByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/babies/{babyId}/by-category")
    public ResponseEntity<List<HealthTrackingResponse>> getByBabyAndCategory(
            @PathVariable Long babyId,
            @RequestParam("category") String categoryName
    ) {
        List<HealthTrackingResponse> response = healthTrackingService.getHealthRecordsByBabyIdAndCategory(babyId, categoryName);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        healthTrackingService.deleteHealthRecord(id);
        return ResponseEntity.noContent().build();
    }
}
