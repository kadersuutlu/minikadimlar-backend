package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.repository.ContentRepository;
import com.juniorscenter.minikadimlar.service.abstracts.ContentService;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import com.juniorscenter.minikadimlar.service.mappers.ContentMapper;
import com.juniorscenter.minikadimlar.service.rules.ContentRules;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentServiceImpl implements ContentService {
    private final ContentMapper contentMapper;
    private final ContentRepository contentRepository;
    private final ContentRules contentRules;

    public ContentServiceImpl(ContentMapper contentMapper, ContentRepository contentRepository, ContentRules contentRules) {
        this.contentMapper = contentMapper;
        this.contentRepository = contentRepository;
        this.contentRules = contentRules;
    }


    @Override
    public ContentResponse getContentById(Long id) {
        Content content= contentRules.checkIfContentExists(id);

        return contentMapper.toResponse(content);
    }

    @Override
    public List<ContentListResponse> getContentList() {
        List<Content> contentList = contentRules.checkIfContentListExists();
        return List.of(new ContentListResponse(contentMapper.toResponseList(contentList)));
    }

    @Override
    public List<ContentListResponse> getContentListByContentAudience(ContentAudience contentAudience) {
        List<Content> contentList = contentRules.checkIfContentListByAudienceExists(contentAudience);

        return List.of(new ContentListResponse(contentMapper.toResponseList(contentList)));
    }

    @Override
    public List<ContentListResponse> searchContent(String keyword) {
        List<Content> filtered = contentRules.checkIfContentListByKeywordExists(keyword);
        return List.of(new ContentListResponse(contentMapper.toResponseList(filtered)));
    }

    @Override
    public void deleteContent(Long id) {
        Content entity = contentRules.checkIfContentExists(id);
        contentRepository.delete(entity);
    }
}
