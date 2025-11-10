package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.WeightRecord;
import com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking.CreateWeightRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.WeightListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking.WeightResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring")
public interface WeightRecordMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "weight", source = "weight")
    @Mapping(target = "weightDate", source = "weightDate")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    WeightRecord fromCreateRequest(CreateWeightRequest request);

    @Mapping(target = "weightDate", source = "weightDate")
    WeightResponse toResponse(WeightRecord entity);

    List<WeightResponse> toResponseList(List<WeightRecord> entities);

    @Mapping(target = "babyId", source = "babyId")
    @Mapping(target = "sessions", source = "records")
    WeightListResponse toListResponse(Long babyId, List<WeightRecord> records);

    default Date map(Instant value){ return value == null ? null : Date.from(value);}    
    default Instant map(Date value){ return value == null ? null : value.toInstant();}
}
