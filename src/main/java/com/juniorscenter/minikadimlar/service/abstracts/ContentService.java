package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateContentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface ContentService {
    ContentResponse createContent(CreateContentRequest request, MultipartFile photoFile);
    ContentResponse getContentById(Long id);
    List<ContentListResponse> getContentList();
    List<ContentListResponse> getContentListByContentAudience(ContentAudience contentAudience);

    List<ContentListResponse> searchContent(String keyword);

    void deleteContent(Long id);
}
