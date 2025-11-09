package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.NutritionTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBottleFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBreastFeedingTrackingManuelRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.EndBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.StartBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/nutrition-tracking")
public class NutritionTrackingController {
    private final NutritionTrackingService nutritionTrackingService;

    public NutritionTrackingController(NutritionTrackingService nutritionTrackingService) {
        this.nutritionTrackingService = nutritionTrackingService;
    }

    @PostMapping("/breast/manual")
    public ResponseEntity<NutritionTrackingResponse> addBreastManual(@RequestBody CreateBreastFeedingTrackingManuelRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.addBreastFeedingTrackingManuel(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/breast/start")
    public ResponseEntity<NutritionTrackingResponse> startBreast(@RequestBody StartBreastFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.startBreastFeedingTracking(request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/breast/end")
    public ResponseEntity<NutritionTrackingResponse> endBreast(@RequestBody EndBreastFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.endBreastFeedingTracking(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bottle/manual")
    public ResponseEntity<NutritionTrackingResponse> addBottleManual(@RequestBody CreateBottleFeedingTrackingRequest request) {
        NutritionTrackingResponse response = nutritionTrackingService.addBottleFeedingTracking(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<java.util.List<NutritionTrackingListResponse>> getListByBaby(@PathVariable Long babyId) {
        java.util.List<NutritionTrackingListResponse> response = nutritionTrackingService.getNutritionTrackingListByBabyId(babyId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/babies/{babyId}/by-date")
    public ResponseEntity<java.util.List<NutritionTrackingListResponse>> getListByBabyAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ) {
        java.time.LocalDate localDate = parseDateFlexible(date);
        java.time.ZoneId zone = java.time.ZoneId.of("UTC");
        java.time.ZonedDateTime zdt = localDate.atStartOfDay(zone);
        java.util.Date queryDate = java.util.Date.from(zdt.toInstant());
        java.util.List<NutritionTrackingListResponse> response = nutritionTrackingService.getNutritionTrackingListByBabyIdAndDate(babyId, queryDate);
        return ResponseEntity.ok(response);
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
