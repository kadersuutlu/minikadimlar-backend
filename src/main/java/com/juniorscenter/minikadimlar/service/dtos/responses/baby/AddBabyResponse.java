package com.juniorscenter.minikadimlar.service.dtos.responses.baby;

import com.juniorscenter.minikadimlar.entity.enums.Gender;
import com.juniorscenter.minikadimlar.entity.enums.Relationship;

import java.util.Date;

public record AddBabyResponse(
        Long id,
        String name,
        Date birthDate,
        Gender gender,
        Relationship relationship,
        String photo,
        Long userId
) {}