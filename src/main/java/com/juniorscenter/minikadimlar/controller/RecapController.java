package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.RecapService;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recap")
@Validated
public class RecapController {
    private final RecapService recapService;

    public RecapController(RecapService recapService) {
        this.recapService = recapService;
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<QuarterlyRecapResponse> getQuarterlyRecap(
            @PathVariable Long babyId,
            @RequestParam(name = "months", required = false, defaultValue = "3") Integer months
    ) {
        QuarterlyRecapResponse response = recapService.getQuarterlyRecap(new QuarterlyRecapRequest(babyId, months));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
