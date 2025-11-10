package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.HeightRecord;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateHeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeightListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.HeightResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring")
public interface HeightRecordMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "height", source = "height")
    @Mapping(target = "heightDate", source = "heightDate")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    HeightRecord fromCreateRequest(CreateHeightRequest request);

    @Mapping(target = "heightDate", source = "heightDate")
    HeightResponse toResponse(HeightRecord entity);

    List<HeightResponse> toResponseList(List<HeightRecord> entities);

    @Mapping(target = "babyId", source = "babyId")
    @Mapping(target = "sessions", source = "records")
    HeightListResponse toListResponse(Long babyId, List<HeightRecord> records);

    default Date map(Instant value){ return value == null ? null : Date.from(value);}    
    default Instant map(Date value){ return value == null ? null : value.toInstant();}
}
