package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.service.abstracts.NutritionTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBottleFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBreastFeedingTrackingManuelRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.EndBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.StartBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/nutrition-tracking")
public class NutritionTrackingController {
    private final NutritionTrackingService nutritionTrackingService;

    public NutritionTrackingController(NutritionTrackingService nutritionTrackingService) {
        this.nutritionTrackingService = nutritionTrackingService;
    }

    @PostMapping("/breast/manual")
    public ResponseEntity<NutritionTrackingResponse> addBreastManual(@Valid @RequestBody CreateBreastFeedingTrackingManuelRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.addBreastFeedingTrackingManuel(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/breast/start")
    public ResponseEntity<NutritionTrackingResponse> startBreast(@Valid @RequestBody StartBreastFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.startBreastFeedingTracking(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/breast/end")
    public ResponseEntity<NutritionTrackingResponse> endBreast(@Valid @RequestBody EndBreastFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.endBreastFeedingTracking(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bottle/manual")
    public ResponseEntity<NutritionTrackingResponse> addBottleManual(@Valid @RequestBody CreateBottleFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.addBottleFeedingTracking(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<java.util.List<NutritionTrackingListResponse>> getListByBaby(@PathVariable Long babyId) {
        java.util.List<NutritionTrackingListResponse> response = nutritionTrackingService.getNutritionTrackingListByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/babies/{babyId}/by-date")
    public ResponseEntity<java.util.List<NutritionTrackingListResponse>> getListByBabyAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ) {
        java.time.LocalDate localDate = parseDateFlexible(date);
        java.time.ZonedDateTime zdt = localDate.atStartOfDay(AppTime.ZONE);
        java.util.Date queryDate = java.util.Date.from(zdt.toInstant());
        java.util.List<NutritionTrackingListResponse> response = nutritionTrackingService.getNutritionTrackingListByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNutritionTracking(@PathVariable Long id) {
        nutritionTrackingService.deleteNutritionTracking(id);
        return ResponseEntity.noContent().build();
    }

    private java.time.LocalDate parseDateFlexible(String value) {
        try {
            return java.time.LocalDate.parse(value);
        } catch (java.time.format.DateTimeParseException ignored) {}
        try {
            java.time.format.DateTimeFormatter trFmt = java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy");
            return java.time.LocalDate.parse(value, trFmt);
        } catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-dd or dd.MM.yyyy");
        }
    }
}
