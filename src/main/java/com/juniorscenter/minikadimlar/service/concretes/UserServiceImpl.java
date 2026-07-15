package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.SecurityService;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.UserService;
import com.juniorscenter.minikadimlar.service.dtos.requests.user.UpdateUserProfileRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.user.UserProfileResponse;
import com.juniorscenter.minikadimlar.service.mappers.UserMapper;
import com.juniorscenter.minikadimlar.service.rules.UserRules;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final SecurityService securityService;
    private final UserRepository userRepository;
    private final UserRules userRules;
    private final UserMapper userMapper;

    public UserServiceImpl(SecurityService securityService,
                            UserRepository userRepository,
                            UserRules userRules,
                            UserMapper userMapper) {
        this.securityService = securityService;
        this.userRepository = userRepository;
        this.userRules = userRules;
        this.userMapper = userMapper;
    }

    @Override
    public UserProfileResponse getMe() {
        Long currentUserId = securityService.getAuthenticatedUserId();
        User user = userRules.checkIfUserExists(currentUserId);
        return userMapper.toProfileResponse(user);
    }

    @Override
    public UserProfileResponse updateMe(UpdateUserProfileRequest request) {
        UpdateUserProfileRequest normalizedRequest = userRules.normalizeUpdateProfileRequest(request);
        userRules.ensureUpdatePayloadNotEmpty(normalizedRequest);

        Long currentUserId = securityService.getAuthenticatedUserId();
        User user = userRules.checkIfUserExists(currentUserId);

        boolean emailChangeRequested = userRules.isEmailChangeRequested(user, normalizedRequest);
        if (emailChangeRequested) {
            userRules.ensureEmailNotExists(normalizedRequest.email());
        }

        boolean phoneChangeRequested = userRules.isPhoneNumberChangeRequested(user, normalizedRequest);
        if (phoneChangeRequested) {
            userRules.ensurePhoneNumberNotExists(normalizedRequest.phoneNumber());
        }

        userMapper.updateUserFromRequest(normalizedRequest, user);

        User saved = userRepository.save(user);
        return userMapper.toProfileResponse(saved);
    }
}
