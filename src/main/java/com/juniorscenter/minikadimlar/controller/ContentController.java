package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.service.abstracts.ContentService;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateContentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ContentResponse> createWithPhoto(
            @Parameter(name = "request", description = "CreateContentRequest body", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = CreateContentRequest.class)))
            @RequestPart("request") @Valid CreateContentRequest request,
            @Parameter(name = "photo", description = "Content photo", required = false,
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {

        ContentResponse response = contentService.createContent(request, photoFile);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContentResponse> getContentById(@PathVariable Long id) {
        ContentResponse response = contentService.getContentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ContentListResponse>> getContentList() {
        List<ContentListResponse> response = contentService.getContentList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-audience")
    public ResponseEntity<List<ContentListResponse>> getContentListByAudience(
            @RequestParam ContentAudience audience) {

        List<ContentListResponse> response =
                contentService.getContentListByContentAudience(audience);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ContentListResponse>> searchContent(
            @RequestParam String keyword) {

        List<ContentListResponse> response = contentService.searchContent(keyword);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContent(@PathVariable Long id) {
        contentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }
}
