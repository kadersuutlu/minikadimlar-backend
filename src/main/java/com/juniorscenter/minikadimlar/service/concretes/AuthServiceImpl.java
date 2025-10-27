package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.jwt.JwtService;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.abstracts.EmailService;
import com.juniorscenter.minikadimlar.service.dtos.requests.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.AuthResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MessageSource messageSource;
    private final EmailService emailService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           MessageSource messageSource,
                           EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.messageSource = messageSource;
        this.emailService = emailService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(msg("user.email.exists"));
        }
        User user = new User();
        user.setUserName(request.userName());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(user.getEmail(), roles);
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
        String access = jwtService.generateAccessToken(user.getEmail(), roles);
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(access, refresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        String email = jwtService.extractEmail(refreshToken);
        if (!jwtService.validateRefreshToken(refreshToken, email)) {
            throw new AuthorizationException(msg("auth.invalid.refresh"));
        }
        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(email, roles);
        String newRefresh = jwtService.generateRefreshToken(email);
        return new AuthResponse(access, newRefresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            String token = jwtService.generatePasswordResetToken(user.getEmail());
            String link = "https://app.minikadimlar/reset-password?token=" + token;
            String subject = msg("email.password.reset.subject");
            String body = msg("email.password.reset.body").replace("{LINK}", link);
            emailService.send(user.getEmail(), subject, body);
        });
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
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
