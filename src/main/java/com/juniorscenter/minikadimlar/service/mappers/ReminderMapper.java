package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateReminderRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.ReminderResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReminderMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "eventType", expression = "java(com.juniorscenter.minikadimlar.entity.enums.EventType.REMINDER)")
    Event toEntity(CreateReminderRequest request);

    @Mapping(target = "babyId", source = "baby.id")
    ReminderResponse toResponse(Event entity);
}
