package com.juniorscenter.minikadimlar.service.dtos.responses.baby;

import com.juniorscenter.minikadimlar.entity.enums.Gender;
import com.juniorscenter.minikadimlar.entity.enums.Relationship;

import java.time.LocalDate;

public record UpdateBabyResponse(
        Long id,
        String name,
        LocalDate birthDate,
        Gender gender,
        Relationship relationship,
        String photo,
        Long userId
) {}
