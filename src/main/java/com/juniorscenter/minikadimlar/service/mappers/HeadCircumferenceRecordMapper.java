package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.HeadCircumferenceRecord;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeadCircumferenceRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeadCircumferenceListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeadCircumferenceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring")
public interface HeadCircumferenceRecordMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "headCircumference", source = "headCircumference")
    @Mapping(target = "headCircumferenceDate", source = "headCircumferenceDate")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    HeadCircumferenceRecord fromCreateRequest(CreateHeadCircumferenceRequest request);

    @Mapping(target = "headCircumferenceDate", source = "headCircumferenceDate")
    HeadCircumferenceResponse toResponse(HeadCircumferenceRecord entity);

    List<HeadCircumferenceResponse> toResponseList(List<HeadCircumferenceRecord> entities);

    @Mapping(target = "babyId", source = "babyId")
    @Mapping(target = "sessions", source = "records")
    HeadCircumferenceListResponse toListResponse(Long babyId, List<HeadCircumferenceRecord> records);

    default Date map(Instant value){ return value == null ? null : Date.from(value);}    
    default Instant map(Date value){ return value == null ? null : value.toInstant();}
}
