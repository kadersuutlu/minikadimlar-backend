package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.juniorscenter.minikadimlar.entity.SleepTracking;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.CreateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.StartSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.UpdateSleepTrackingRequest;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring")
public interface SleepTrackingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "durationMinutes", ignore = true)
    SleepTracking sleepTrackingFromCreateRequest(CreateSleepTrackingRequest request);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "endedAt", ignore = true)
    @Mapping(target = "durationMinutes", ignore = true)
    SleepTracking sleepTrackingFromStartRequest(StartSleepTrackingRequest request);

    void updateSleepSessionFromRequest(UpdateSleepTrackingRequest request, @MappingTarget SleepTracking sleepSession);

    @Mapping(target = "startedAt", expression = "java(entity.getStartedAt() != null ? entity.getStartedAt().toInstant() : null)")
    @Mapping(target = "endedAt", expression = "java(entity.getEndedAt() != null ? entity.getEndedAt().toInstant() : null)")
    SleepTrackingResponse toResponse(SleepTracking entity);

    List<SleepTrackingResponse> toResponseList(List<SleepTracking> entities);

    default Date map(Instant value) {
        return value == null ? null : Date.from(value);
    }
}
