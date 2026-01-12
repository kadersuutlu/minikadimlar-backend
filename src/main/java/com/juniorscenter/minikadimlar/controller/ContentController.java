package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.service.abstracts.ContentService;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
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
