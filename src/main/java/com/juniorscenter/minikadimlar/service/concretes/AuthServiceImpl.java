package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.jwt.JwtService;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.dtos.requests.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.RegisterRequest;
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

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           MessageSource messageSource) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.messageSource = messageSource;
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
        String username = jwtService.extractUsername(refreshToken);
        if (!jwtService.validateRefreshToken(refreshToken, username)) {
            throw new AuthorizationException(msg("auth.invalid.refresh"));
        }
        List<String> roles = List.of("ROLE_USER");
        String access = jwtService.generateAccessToken(username, roles);
        String newRefresh = jwtService.generateRefreshToken(username);
        return new AuthResponse(access, newRefresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
