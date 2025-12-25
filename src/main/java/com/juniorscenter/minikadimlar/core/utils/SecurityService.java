package com.juniorscenter.minikadimlar.core.utils;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SecurityService {

    private final UserRepository userRepository;
    private final MessageSource messageSource;

    public SecurityService(UserRepository userRepository, MessageSource messageSource) {
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }

    public String getAuthenticatedEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            throw new AuthorizationException("Unauthorized.");
        }
        return auth.getName();
    }

    public Long getAuthenticatedUserId() {
        String email = getAuthenticatedEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.notfound")));
        return user.getId();
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}