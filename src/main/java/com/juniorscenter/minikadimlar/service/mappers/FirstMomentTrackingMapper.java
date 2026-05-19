package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.entity.FirstMomentTracking;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.CreateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.UpdateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring", uses = FileUrlMapper.class)
public interface FirstMomentTrackingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "baby.id", source = "babyId")
    @Mapping(target = "date", expression = "java(toLocalDate(request.date()))")
    FirstMomentTracking fromCreateRequest(CreateFirstMomentRequest request);

    @Mapping(target = "baby", ignore = true)
    @Mapping(target = "photo", ignore = true)
    @Mapping(target = "date", expression = "java(toLocalDate(request.date()))")
    void updateFromRequest(UpdateFirstMomentRequest request,
                           @MappingTarget FirstMomentTracking entity);


    @Mapping(target = "babyId", source = "baby.id")
    @Mapping(target = "date", expression = "java(toDate(entity.getDate()))")
    @Mapping(target = "photo", source = "photo", qualifiedByName = "toPublicFileUrl")
    FirstMomentResponse toResponse(FirstMomentTracking entity);

    List<FirstMomentResponse> toResponseList(List<FirstMomentTracking> entities);

    default LocalDate toLocalDate(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    default Date toDate(LocalDate localDate) {
        if (localDate == null) return null;
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
