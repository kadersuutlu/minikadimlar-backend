package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.GrowthTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeadCircumferenceRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateWeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateHeadCircumferenceRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateHeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.UpdateWeightRequest;
import jakarta.validation.Valid;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeadCircumferenceListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeadCircumferenceResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeightListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeightResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.WeightListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.WeightResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/growth-tracking")
public class GrowthTrackingController {
    private final GrowthTrackingService growthTrackingService;

    public GrowthTrackingController(GrowthTrackingService growthTrackingService) {
        this.growthTrackingService = growthTrackingService;
    }

    @GetMapping("/heights/babies/{babyId}")
    public ResponseEntity<java.util.List<HeightListResponse>> getHeightsByBaby(@PathVariable Long babyId) {
        java.util.List<HeightListResponse> response = growthTrackingService.getHeightTrackingListByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/weights/babies/{babyId}")
    public ResponseEntity<java.util.List<WeightListResponse>> getWeightsByBaby(@PathVariable Long babyId) {
        java.util.List<WeightListResponse> response = growthTrackingService.getWeightTrackingListByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/heads/babies/{babyId}")
    public ResponseEntity<java.util.List<HeadCircumferenceListResponse>> getHeadsByBaby(@PathVariable Long babyId) {
        java.util.List<HeadCircumferenceListResponse> response = growthTrackingService.getHeadCircumferenceTrackingListByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/height")
    public ResponseEntity<HeightResponse> createHeight(@Valid @RequestBody CreateHeightRequest request) {
        HeightResponse response = growthTrackingService.createHeight(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/weight")
    public ResponseEntity<WeightResponse> createWeight(@Valid @RequestBody CreateWeightRequest request) {
        WeightResponse response = growthTrackingService.createWeight(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/head-circumference")
    public ResponseEntity<HeadCircumferenceResponse> createHeadCircumference(@Valid @RequestBody CreateHeadCircumferenceRequest request) {
        HeadCircumferenceResponse response = growthTrackingService.createHeadCircumference(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/height/{id}")
    public ResponseEntity<HeightResponse> updateHeight(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateHeightRequest request) {
        return ResponseEntity.ok(growthTrackingService.updateHeight(id, request));
    }

    @PutMapping("/weight/{id}")
    public ResponseEntity<WeightResponse> updateWeight(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateWeightRequest request) {
        return ResponseEntity.ok(growthTrackingService.updateWeight(id, request));
    }

    @PutMapping("/head-circumference/{id}")
    public ResponseEntity<HeadCircumferenceResponse> updateHeadCircumference(@PathVariable Long id,
                                                                             @Valid @RequestBody UpdateHeadCircumferenceRequest request) {
        return ResponseEntity.ok(growthTrackingService.updateHeadCircumference(id, request));
    }

    @DeleteMapping("/height/{id}")
    public ResponseEntity<Void> deleteHeight(@PathVariable Long id) {
        growthTrackingService.deleteHeightRecord(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/weight/{id}")
    public ResponseEntity<Void> deleteWeight(@PathVariable Long id) {
        growthTrackingService.deleteWeightRecord(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/head-circumference/{id}")
    public ResponseEntity<Void> deleteHeadCircumference(@PathVariable Long id) {
        growthTrackingService.deleteHeadCircumferenceRecord(id);
        return ResponseEntity.noContent().build();
    }
}
