package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.DiaperTracking;
import com.juniorscenter.minikadimlar.service.dtos.requests.diaperTracking.CreateDiaperTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring")
public interface DiaperTrackingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    DiaperTracking diaperTrackingFromCreateRequest(CreateDiaperTrackingRequest request);

    DiaperTrackingResponse toResponse(DiaperTracking entity);

    List<DiaperTrackingResponse> toListResponse(List<DiaperTracking> entities);

    default Date map(Instant value) {
        return value == null ? null : Date.from(value);
    }
}
