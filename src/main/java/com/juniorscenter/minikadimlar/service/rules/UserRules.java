package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.dtos.requests.user.UpdateUserProfileRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserRules {

    private final UserRepository userRepository;
    private final MessageSource messageSource;

    public UserRules(UserRepository userRepository, MessageSource messageSource) {
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }

    public User checkIfUserExists(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(msg("user.notfound")));
    }

    public UpdateUserProfileRequest normalizeUpdateProfileRequest(UpdateUserProfileRequest request) {
        if (request == null) {
            return null;
        }

        return new UpdateUserProfileRequest(
                normalizeToNull(request.userName()),
                normalizeToNull(request.email()),
                normalizeToNull(request.phoneNumber())
        );
    }

    public void ensureUpdatePayloadNotEmpty(UpdateUserProfileRequest request) {
        if (request == null) {
            throw new BusinessException(msg("validation.invalid"));
        }

        boolean hasAny = hasText(request.userName()) || hasText(request.email()) || hasText(request.phoneNumber());
        if (!hasAny) {
            throw new BusinessException(msg("validation.invalid"));
        }
    }

    public boolean isEmailChangeRequested(User user, UpdateUserProfileRequest request) {
        if (user == null || request == null || !hasText(request.email())) {
            return false;
        }

        String newEmail = request.email().trim();
        return user.getEmail() == null || !user.getEmail().equalsIgnoreCase(newEmail);
    }

    public void ensureEmailNotExists(String email) {
        if (!hasText(email)) {
            return;
        }

        String normalized = email.trim();
        if (userRepository.existsByEmailIgnoreCase(normalized)) {
            throw new BusinessException(msg("user.email.exists"));
        }
    }

    public boolean isPhoneNumberChangeRequested(User user, UpdateUserProfileRequest request) {
        if (user == null || request == null || !hasText(request.phoneNumber())) {
            return false;
        }

        String newPhone = request.phoneNumber().trim();
        return user.getPhoneNumber() == null || !user.getPhoneNumber().equals(newPhone);
    }

    public void ensurePhoneNumberNotExists(String phoneNumber) {
        if (!hasText(phoneNumber)) {
            return;
        }

        String normalized = phoneNumber.trim();
        if (userRepository.existsByPhoneNumber(normalized)) {
            throw new BusinessException(msg("user.phoneNumber.exists"));
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String normalizeToNull(String value) {
        if (!hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
