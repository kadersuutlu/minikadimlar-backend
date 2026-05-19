package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.service.abstracts.DiaperTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.diaperTracking.CreateDiaperTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/diaper-tracking")
public class DiaperTrackingController {
    private final DiaperTrackingService diaperTrackingService;

    public DiaperTrackingController(DiaperTrackingService diaperTrackingService) {
        this.diaperTrackingService = diaperTrackingService;
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<List<DiaperTrackingListResponse>> getDiaperTrackingListByBabyId(@PathVariable Long babyId){
        List<DiaperTrackingListResponse> response = diaperTrackingService.getDiaperTrackingListByBabyId(babyId);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/babies/{babyId}/by-date")
    public ResponseEntity<List<DiaperTrackingListResponse>> getDiaperTrackingListByBabyIdAndDate(
            @PathVariable Long babyId,
            @RequestParam String date
    ){
        LocalDate localDate = parseDateFlexible(date);
        ZonedDateTime zdt = localDate.atStartOfDay(AppTime.ZONE);
        Date queryDate = Date.from(zdt.toInstant());
        List<DiaperTrackingListResponse> response = diaperTrackingService.getDiaperTrackingListByBabyIdAndDate(babyId, queryDate);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/add-diaper-tracking")
    public ResponseEntity<DiaperTrackingResponse> createDiaperTracking(@RequestBody CreateDiaperTrackingRequest request){
        DiaperTrackingResponse response = diaperTrackingService.createDiaperTracking(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiaperTracking(@PathVariable Long id) {
        diaperTrackingService.deleteDiaperTracking(id);
        return ResponseEntity.noContent().build();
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

}
