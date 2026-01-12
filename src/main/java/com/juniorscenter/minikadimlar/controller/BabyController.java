package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.BabyService;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.AddBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.AddBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.GetBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.UpdateBabyResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/baby")
public class BabyController {
    private final BabyService babyService;

    public BabyController(BabyService babyService) {
        this.babyService = babyService;
    }

    @PostMapping(value = "/addBaby", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AddBabyResponse> addBaby(
            @Parameter(name = "request", description = "AddBabyRequest body", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AddBabyRequest.class)))
            @RequestPart("request") @Valid AddBabyRequest request,
            @Parameter(name = "photo", description = "Baby photo", required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {

        AddBabyResponse response = babyService.addBaby(request, photoFile);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<GetBabyResponse> getById(@PathVariable Long id){
        GetBabyResponse response = babyService.getById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GetBabyResponse>> getByUserId(@PathVariable Long userId) {
        List<GetBabyResponse> responses = babyService.getByUserId(userId);
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

   
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UpdateBabyResponse> updateBaby(
            @PathVariable Long id,
            @Parameter(name = "request", description = "UpdateBabyRequest body", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UpdateBabyRequest.class)))
            @RequestPart(value = "request", required = false) @Valid UpdateBabyRequest request,
            @Parameter(name = "photo", description = "Baby photo (new)", required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {

        UpdateBabyResponse response = babyService.updateBaby(id, request, photoFile);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBaby(@PathVariable Long id) {
        babyService.deleteBaby(id);
        return ResponseEntity.noContent().build();
    }

    

}
