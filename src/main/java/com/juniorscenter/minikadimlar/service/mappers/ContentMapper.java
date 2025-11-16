package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ContentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContentMapper {

    @Mapping(target = "contentAudience", expression = "java(entity.getContentAudience() != null ? entity.getContentAudience().name() : null)")
    ContentResponse toResponse(Content entity);
}
