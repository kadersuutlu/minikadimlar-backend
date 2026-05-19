package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateContentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = FileUrlMapper.class)
public interface ContentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "readingTime", ignore = true)
    Content fromCreateRequest(CreateContentRequest request);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "contentAudience", expression = "java(entity.getContentAudience() != null ? entity.getContentAudience().name() : null)")
    @Mapping(target = "photo", source = "photo", qualifiedByName = "toPublicFileUrl")
    @Mapping(target = "readingTime", expression = "java(com.juniorscenter.minikadimlar.entity.Content.calculateReadingTime(entity.getText()))")
    ContentResponse toResponse(Content entity);

    List<ContentResponse> toResponseList(List<Content> entities);

    default ContentListResponse toListResponse(List<Content> entities) {
        return new ContentListResponse(toResponseList(entities));
    }
}
