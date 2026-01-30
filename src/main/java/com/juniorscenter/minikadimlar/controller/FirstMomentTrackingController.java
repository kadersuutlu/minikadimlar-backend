package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.FirstMomentTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.CreateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.UpdateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentTrackingListResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/first-moments")
public class FirstMomentTrackingController {

    private final FirstMomentTrackingService firstMomentTrackingService;

    public FirstMomentTrackingController(FirstMomentTrackingService firstMomentTrackingService) {
        this.firstMomentTrackingService = firstMomentTrackingService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FirstMomentResponse> createFirstMoment(
            @Parameter(name = "request", description = "CreateFirstMomentRequest body", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CreateFirstMomentRequest.class)))
            @RequestPart("request") CreateFirstMomentRequest request,
            @Parameter(name = "photo", description = "First moment photo", required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {

        FirstMomentResponse response = firstMomentTrackingService.createFirstMoment(request, photoFile);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FirstMomentResponse> updateFirstMoment(
            @PathVariable Long id,
            @Parameter(name = "request", description = "UpdateFirstMomentRequest body", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateFirstMomentRequest.class)))
            @RequestPart("request") UpdateFirstMomentRequest request,
            @Parameter(name = "photo", description = "Updated first moment photo", required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {

        FirstMomentResponse response = firstMomentTrackingService.updateFirstMoment(id, request, photoFile);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/babies/{babyId}")
    public ResponseEntity<FirstMomentTrackingListResponse> getFirstMomentsByBabyId(@PathVariable Long babyId) {
        FirstMomentTrackingListResponse response = firstMomentTrackingService.getFirstMomentsByBabyId(babyId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FirstMomentResponse> getFirstMomentById(@PathVariable Long id) {
        FirstMomentResponse response = firstMomentTrackingService.getFirstMomentById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFirstMoment(@PathVariable Long id) {
        firstMomentTrackingService.deleteFirstMoment(id);
        return ResponseEntity.noContent().build();
    }
}
