package com.juniorscenter.minikadimlar.service.dtos.requests.user;

import jakarta.validation.constraints.Pattern;

public record UpdateUserProfileRequest(
        @Pattern(regexp = "^$|^(?=.{3,50}$)(?=.*\\S).*$", message = "{validation.size}")
        String userName,

        @Pattern(regexp = "^$|^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|net|org|edu|gov|tr)$", message = "{validation.email}")
        String email,

        @Pattern(regexp = "^$|^\\+?[0-9]{10,15}$", message = "{validation.phone}")
        String phoneNumber
) {
}
