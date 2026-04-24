package com.juniorscenter.minikadimlar.service.mappers;

import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface RecapMapper {

    @Mapping(target = "babyId", source = "babyId")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "periodStart", source = "periodStart")
    @Mapping(target = "periodEnd", source = "periodEnd")
    @Mapping(target = "sleepDays", source = "sleepDays")
    @Mapping(target = "sleepText", source = "sleepText")
    @Mapping(target = "totalFedMl", source = "totalFedMl")
    @Mapping(target = "totalFedText", source = "totalFedText")
    @Mapping(target = "totalFedHour", source = "totalFedHour")
    @Mapping(target = "totalFedHourText", source = "totalFedHourText")
    @Mapping(target = "weightGainKg", source = "weightGainKg")
    @Mapping(target = "weightGainText", source = "weightGainText")
    @Mapping(target = "heightGainCm", source = "heightGainCm")
    @Mapping(target = "heightGainText", source = "heightGainText")
    QuarterlyRecapResponse toRecapResponse(Long babyId,
                                           String title,
                                           Instant periodStart,
                                           Instant periodEnd,
                                           Long sleepDays,
                                           String sleepText,
                                           Long totalFedMl,
                                           String totalFedText,
                                           Double totalFedHour,
                                           String totalFedHourText,
                                           Double weightGainKg,
                                           String weightGainText,
                                           Double heightGainCm,
                                           String heightGainText);
}
