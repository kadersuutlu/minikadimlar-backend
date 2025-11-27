package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.service.dtos.requests.event.CreateAppointmentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.event.AppointmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "eventType", expression = "java(com.juniorscenter.minikadimlar.entity.enums.EventType.APPOINTMENT)")
    Event toEntity(CreateAppointmentRequest request);

    @Mapping(target = "babyId", source = "baby.id")
    AppointmentResponse toResponse(Event entity);
}