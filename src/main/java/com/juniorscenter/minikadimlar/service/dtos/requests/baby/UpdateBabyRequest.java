package com.juniorscenter.minikadimlar.service.dtos.requests.baby;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.juniorscenter.minikadimlar.entity.enums.Gender;
import com.juniorscenter.minikadimlar.entity.enums.Relationship;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record UpdateBabyRequest(
        @NotBlank(message = "{baby.name.required}")
        String name,

        @NotNull(message = "{baby.birthdate.required}")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSX", timezone = "UTC")
        Date birthDate,

        @NotNull(message = "{baby.gender.required}")
        Gender gender,

        @NotNull(message = "{baby.relationship.required}")
        Relationship relationship,

        @Schema(hidden = true)
        String photo,

        @NotNull(message = "{baby.userId.required}")
        Long userId
) {}
