package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.ReadingList;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReadingListMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user.id", source = "userId")
    @Mapping(target = "content.id", source = "contentId")
    ReadingList readingListFromCreateRequest(CreateReadingListRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "contentId", source = "content.id")
    ReadingListResponse toResponse(ReadingList entity);

    List<ReadingListResponse> toResponseList(List<ReadingList> entities);
}
