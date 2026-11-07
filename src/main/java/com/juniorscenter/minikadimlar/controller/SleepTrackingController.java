package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.service.abstracts.SleepTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.CreateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.StartSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.UpdateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/sleep-tracking")
public class SleepTrackingController {
    private final SleepTrackingService sleepTrackingService;

    public SleepTrackingController(SleepTrackingService sleepTrackingService) {
        this.sleepTrackingService = sleepTrackingService;
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<List<SleepTrackingListResponse>> getSleepTrackingListByBabyId(@PathVariable Long babyId){
        List<SleepTrackingListResponse> response = sleepTrackingService.getSleepTrackingListByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Devam eden uyku kaydı. Varsa 200 + kayıt (endedAt boş), yoksa 204 (gövde yok).
     */
    @GetMapping("/babies/{babyId}/active")
    public ResponseEntity<SleepTrackingResponse> getActiveSleepTracking(@PathVariable Long babyId){
        SleepTrackingResponse response = sleepTrackingService.getActiveSleepTracking(babyId);
        if (response == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/babies/{babyId}/by-date")
    public ResponseEntity<List<SleepTrackingListResponse>> getSleepTrackingListByBabyIdAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ){
        LocalDate localDate = parseDateFlexible(date);
        ZonedDateTime zdt = localDate.atStartOfDay(AppTime.ZONE);
        Date queryDate = Date.from(zdt.toInstant());
        List<SleepTrackingListResponse> response = sleepTrackingService.getSleepTrackingListByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private LocalDate parseDateFlexible(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {}
        try {
            DateTimeFormatter trFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            return LocalDate.parse(value, trFmt);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-dd or dd.MM.yyyy");
        }
    }

    @PostMapping("/manual")
    public ResponseEntity<SleepTrackingResponse> addSleepTrackingManual(@RequestBody CreateSleepTrackingRequest request){
        SleepTrackingResponse response = sleepTrackingService.addSleepTrackingManuel(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/start")
    public ResponseEntity<SleepTrackingResponse> startSleepTracking(@RequestBody StartSleepTrackingRequest request){
        SleepTrackingResponse response = sleepTrackingService.startSleepTracking(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/end")
    public ResponseEntity<SleepTrackingResponse> endSleepTracking(@RequestBody UpdateSleepTrackingRequest request){
        SleepTrackingResponse response = sleepTrackingService.endSleepTracking(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSleepTracking(@PathVariable Long id) {
        sleepTrackingService.deleteSleepTracking(id);
        return ResponseEntity.noContent().build();
    }
}