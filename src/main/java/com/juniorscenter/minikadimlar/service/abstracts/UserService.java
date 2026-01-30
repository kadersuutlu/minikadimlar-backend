package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.user.UpdateUserProfileRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.user.UserProfileResponse;

public interface UserService {
    UserProfileResponse getMe();

    UserProfileResponse updateMe(UpdateUserProfileRequest request);
}
