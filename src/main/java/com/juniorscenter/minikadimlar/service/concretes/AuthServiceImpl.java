package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthenticationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.jwt.JwtService;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.abstracts.EmailService;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ChangePasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.AuthResponse;
import com.juniorscenter.minikadimlar.service.rules.PasswordRules;
import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MessageSource messageSource;
    private final EmailService emailService;
    private final ResetPasswordEmailRenderer resetPasswordEmailRenderer;
    private final String publicBaseUrl;

    private final Set<String> usedRefreshTokens = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           MessageSource messageSource,
                           EmailService emailService,
                           ResetPasswordEmailRenderer resetPasswordEmailRenderer,
                           @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.messageSource = messageSource;
        this.emailService = emailService;
        this.resetPasswordEmailRenderer = resetPasswordEmailRenderer;
        this.publicBaseUrl = publicBaseUrl == null ? null : StringUtils.trimTrailingCharacter(publicBaseUrl, '/');
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(msg("user.email.exists"));
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new BusinessException(msg("user.phoneNumber.exists"));
        }
        if (!PasswordRules.strongEnough(request.password())) {
            throw new BusinessException(msg("auth.password.weak"));
        }
        User user = new User();
        user.setUserName(request.userName());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(user.getEmail(), roles, user.getId());
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(access, refresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AuthorizationException(msg("auth.invalid.credentials"));
        }
        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(user.getEmail(), roles, user.getId());
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(access, refresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        if (usedRefreshTokens.contains(refreshToken)) {
            throw new JwtException(msg("auth.invalid.refresh"));
        }
        String email = jwtService.extractEmail(refreshToken);
        if (!jwtService.validateRefreshToken(refreshToken, email)) {
            throw new AuthorizationException(msg("auth.invalid.refresh"));
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));
        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(email, roles, user.getId());
        String newRefresh = jwtService.generateRefreshToken(email);
        usedRefreshTokens.add(refreshToken);
        return new AuthResponse(access, newRefresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            String token = jwtService.generatePasswordResetToken(user.getEmail());
            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
            String link = publicBaseUrl + "/api/auth/reset-password-link#token=" + encodedToken;
            String subject = msg("email.password.reset.subject");
            try {
                String body = resetPasswordEmailRenderer.render(link);
                emailService.send(user.getEmail(), subject, body);
            } catch (IOException e) {
                throw new BusinessException(msg("email.send.failure") + e.getMessage());
            }
        });
    }

    @Override
    public String forgotPasswordToken(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));
        return jwtService.generatePasswordResetToken(user.getEmail());
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException(msg("auth.password.mismatch"));
        }
        String email = jwtService.extractEmail(request.token());
        if (!jwtService.validatePasswordResetToken(request.token(), email)) {
            throw new AuthorizationException(msg("auth.invalid.token"));
        }
        if (!PasswordRules.strongEnough(request.newPassword())) {
            throw new BusinessException(msg("auth.password.weak"));
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthenticationException(msg("auth.unauthorized"));
        }
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new AuthorizationException(msg("auth.invalid.currentpassword"));
        }
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BusinessException(msg("auth.password.mismatch"));
        }
        if (!PasswordRules.strongEnough(request.newPassword())) {
            throw new BusinessException(msg("auth.password.weak"));
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthenticationException(msg("auth.unauthorized"));
        }
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));

        userRepository.deleteByIdNative(user.getId());
        userRepository.flush();
    }

    private String msg(String key) {
        try {
            return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
        } catch (NoSuchMessageException ex) {
            try {
                return messageSource.getMessage(key, null, Locale.ENGLISH);
            } catch (NoSuchMessageException ex2) {
                return key;
            }
        }
    }
}
