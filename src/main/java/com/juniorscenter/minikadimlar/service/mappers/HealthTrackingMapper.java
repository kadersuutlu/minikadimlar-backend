package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.HealthTracking;
import com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking.HealthTrackingResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.healthTracking.CreateHealthTrackingRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HealthTrackingMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "category.name", source = "category")
    @Mapping(target = "recordTime", source = "trackingDate")
    @Mapping(target = "notes", source = "notes")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    HealthTracking fromCreateRequest(CreateHealthTrackingRequest request);

    @Mapping(target = "category", expression = "java(entity.getCategory() != null ? entity.getCategory().getName() : null)")
    @Mapping(target = "trackingDate", expression = "java(entity.getRecordTime() != null ? entity.getRecordTime().toInstant() : null)")
    HealthTrackingResponse toResponse(HealthTracking entity);

    java.util.List<HealthTrackingResponse> toResponseList(java.util.List<HealthTracking> entities);

    default java.util.Date map(java.time.Instant instant) {
        return instant == null ? null : java.util.Date.from(instant);
    }
}
