package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.service.abstracts.ReadingListService;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.DeleteReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reading-list")
public class ReadingListController {

    private final ReadingListService readingListService;

    public ReadingListController(ReadingListService readingListService) {
        this.readingListService = readingListService;
    }

    @PostMapping
    public ResponseEntity<ReadingListResponse> addToReadingList(
            @RequestBody @Valid CreateReadingListRequest request) {

        ReadingListResponse response = readingListService.addContentToReadingList(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping
    public ResponseEntity<Void> removeFromReadingList(
            @RequestBody @Valid DeleteReadingListRequest request) {

        readingListService.removeFromReadingList(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<ReadingListListResponse> getReadingList(
            @RequestParam Long userId,
            @RequestParam ContentAudience audience) {

        ReadingListListResponse response =
                readingListService.getReadingListByAudience(userId, audience);
        return ResponseEntity.ok(response);
    }

}