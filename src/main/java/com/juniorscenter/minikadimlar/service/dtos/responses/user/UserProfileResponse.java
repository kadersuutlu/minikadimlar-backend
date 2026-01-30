package com.juniorscenter.minikadimlar.service.dtos.responses.user;

public record UserProfileResponse(
        Long id,
        String userName,
        String email,
        String phoneNumber
) {
}
