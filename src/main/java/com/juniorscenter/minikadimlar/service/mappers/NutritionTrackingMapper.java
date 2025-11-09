package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.BottleFeedingTracking;
import com.juniorscenter.minikadimlar.entity.BreastFeedingTracking;
import com.juniorscenter.minikadimlar.entity.NutritionTracking;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBottleFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.CreateBreastFeedingTrackingManuelRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking.StartBreastFeedingTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Mapper(componentModel = "spring")
public interface NutritionTrackingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "durationMinutes", ignore = true) 
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    BreastFeedingTracking breastFromManual(CreateBreastFeedingTrackingManuelRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "durationMinutes", ignore = true)
    @Mapping(target = "endedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    BreastFeedingTracking breastFromStart(StartBreastFeedingTrackingRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    BottleFeedingTracking bottleFromCreate(CreateBottleFeedingTrackingRequest request);

    @Mapping(target = "type", constant = "BREAST")
    @Mapping(target = "startedAt", expression = "java(toInstant(entity.getStartedAt()))")
    @Mapping(target = "endedAt", expression = "java(toInstant(entity.getEndedAt()))")
    @Mapping(target = "durationMinutes", expression = "java(entity.getDurationMinutes() != null ? entity.getDurationMinutes().longValue() : null)")
    @Mapping(target = "amountMl", ignore = true)
    @Mapping(target = "breastSide", source = "side")
    NutritionTrackingResponse toResponse(BreastFeedingTracking entity);

    @Mapping(target = "type", constant = "BOTTLE")
    @Mapping(target = "startedAt", expression = "java(toInstant(entity.getStartedAt()))")
    @Mapping(target = "endedAt", expression = "java(toInstant(entity.getEndedAt()))")
    @Mapping(target = "durationMinutes", ignore = true)
    @Mapping(target = "amountMl", source = "amountMl")
    @Mapping(target = "breastSide", ignore = true)
    NutritionTrackingResponse toResponse(BottleFeedingTracking entity);

    default NutritionTrackingResponse toResponse(NutritionTracking entity) {
        if (entity instanceof BreastFeedingTracking b) {
            return toResponse(b);
        } else if (entity instanceof BottleFeedingTracking btl) {
            return toResponse(btl);
        }
        return null;
    }

    default List<NutritionTrackingResponse> toResponseList(List<NutritionTracking> entities) {
        return entities == null ? List.of() : entities.stream()
                .map(this::toResponse)
                .filter(Objects::nonNull)
                .toList();
    }

    default Instant toInstant(java.util.Date value) {
        return value == null ? null : value.toInstant();
    }

    default java.util.Date map(Instant value) {
        return value == null ? null : java.util.Date.from(value);
    }
}
