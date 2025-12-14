package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface RecapMapper {

    @Mapping(target = "babyId", source = "babyId")
    @Mapping(target = "periodStart", source = "periodStart")
    @Mapping(target = "periodEnd", source = "periodEnd")
    @Mapping(target = "sleepDays", source = "sleepDays")
    @Mapping(target = "totalFedMl", source = "totalFedMl")
    @Mapping(target = "weightGainKg", source = "weightGainKg")
    @Mapping(target = "heightGainCm", source = "heightGainCm")
    QuarterlyRecapResponse toRecapResponse(Long babyId,
                                           Instant periodStart,
                                           Instant periodEnd,
                                           Long sleepDays,
                                           Long totalFedMl,
                                           Double weightGainKg,
                                           Double heightGainCm);
}
