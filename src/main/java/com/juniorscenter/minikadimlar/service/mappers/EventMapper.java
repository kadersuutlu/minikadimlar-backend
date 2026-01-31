package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.EventResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "babyId", source = "baby.id")
    EventResponse toResponse(Event entity);
}
