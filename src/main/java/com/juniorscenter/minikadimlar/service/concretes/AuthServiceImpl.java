package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthenticationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.jwt.JwtService;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.entity.UserRole;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.abstracts.EmailService;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ChangePasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResendVerificationCodeRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.VerifyEmailRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.AuthResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.RegisterResponse;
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
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    private final boolean logVerificationCode;
    // Mobil doğrulama ekranı hazır olana kadar kapalı tutulur (APP_EMAIL_VERIFICATION_ENABLED=true ile açılır)
    private final boolean emailVerificationEnabled;

    private static final Duration VERIFICATION_CODE_TTL = Duration.ofMinutes(10);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private static final int MAX_VERIFICATION_ATTEMPTS = 5;
    private final SecureRandom secureRandom = new SecureRandom();

    private final Set<String> usedRefreshTokens = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           MessageSource messageSource,
                           EmailService emailService,
                           ResetPasswordEmailRenderer resetPasswordEmailRenderer,
                           @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl,
                           @Value("${app.email-verification.log-code:false}") boolean logVerificationCode,
                           @Value("${app.email-verification.enabled:false}") boolean emailVerificationEnabled) {
        this.logVerificationCode = logVerificationCode;
        this.emailVerificationEnabled = emailVerificationEnabled;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.messageSource = messageSource;
        this.emailService = emailService;
        this.resetPasswordEmailRenderer = resetPasswordEmailRenderer;
        this.publicBaseUrl = publicBaseUrl == null ? null : StringUtils.trimTrailingCharacter(publicBaseUrl, '/');
    }

    /**
     * Kayıt: kullanıcı "doğrulanmamış" olarak oluşturulur ve e-postasına 6 haneli kod gider.
     * Aynı e-posta ile daha önce yapılmış ama doğrulanmamış bir kayıt varsa, o kayıt
     * yeni bilgilerle güncellenir. Böylece kullanıcı geri dönüp bilgilerini düzeltebilir
     * ve "e-posta zaten mevcut" hatasında takılı kalmaz.
     */
    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        Optional<User> existing = userRepository.findByEmail(request.email());
        if (existing.isPresent() && existing.get().isEmailVerified()) {
            throw new BusinessException(msg("user.email.exists"));
        }
        User user = existing.orElseGet(User::new);

        String phone = request.phoneNumber();
        if (phone != null && !phone.equals(user.getPhoneNumber())
                && userRepository.existsByPhoneNumber(phone)) {
            throw new BusinessException(msg("user.phoneNumber.exists"));
        }
        if (!PasswordRules.strongEnough(request.password())) {
            throw new BusinessException(msg("auth.password.weak"));
        }

        user.setUserName(request.userName());
        user.setEmail(request.email());
        user.setPhoneNumber(phone);
        user.setPassword(passwordEncoder.encode(request.password()));

        if (!emailVerificationEnabled) {
            // Doğrulama kapalıyken eski davranış: kullanıcı doğrulanmış sayılır ve token'lar hemen döner.
            // Böylece doğrulama ekranı olmayan eski mobil sürüm bozulmaz.
            user.setEmailVerified(true);
            clearVerificationCode(user);
            userRepository.save(user);
            List<String> roles = resolveRoles(user);
            String access = jwtService.generateAccessToken(user.getEmail(), roles, user.getId());
            String refresh = jwtService.generateRefreshToken(user.getEmail());
            return RegisterResponse.withTokens(user.getEmail(), access, refresh,
                    jwtService.extractExpiration(access).getTime());
        }

        user.setEmailVerified(false);
        // Kısa sürede tekrar kayıt denenirse yeni kod gönderilmez, önceki kod geçerli kalır
        if (!isInResendCooldown(user)) {
            issueVerificationCode(user);
        }
        userRepository.save(user);

        return RegisterResponse.verificationRequired(user.getEmail(), VERIFICATION_CODE_TTL.toSeconds());
    }

    @Override
    @Transactional(dontRollbackOn = BusinessException.class) // yanlış deneme sayacı kaydedilsin
    public AuthResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(msg("auth.verification.invalid")));

        if (user.isEmailVerified()) {
            throw new BusinessException(msg("auth.verification.alreadyVerified"));
        }
        if (user.getEmailVerificationCodeHash() == null
                || user.getEmailVerificationExpiresAt() == null
                || Instant.now().isAfter(user.getEmailVerificationExpiresAt())) {
            throw new BusinessException(msg("auth.verification.expired"));
        }
        int attempts = user.getEmailVerificationAttempts() == null ? 0 : user.getEmailVerificationAttempts();
        if (attempts >= MAX_VERIFICATION_ATTEMPTS) {
            throw new BusinessException(msg("auth.verification.tooManyAttempts"));
        }
        if (!passwordEncoder.matches(request.code(), user.getEmailVerificationCodeHash())) {
            user.setEmailVerificationAttempts(attempts + 1);
            userRepository.save(user);
            throw new BusinessException(msg("auth.verification.invalid"));
        }

        user.setEmailVerified(true);
        clearVerificationCode(user);
        userRepository.save(user);

        List<String> roles = resolveRoles(user);
        String access = jwtService.generateAccessToken(user.getEmail(), roles, user.getId());
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(access, refresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    @Override
    @Transactional
    public void resendVerificationCode(ResendVerificationCodeRequest request) {
        Optional<User> found = userRepository.findByEmail(request.email());
        // Hesap yoksa veya zaten doğrulanmışsa sessizce dön: e-postanın kayıtlı olup olmadığı belli olmasın
        if (found.isEmpty() || found.get().isEmailVerified()) {
            return;
        }
        User user = found.get();
        if (isInResendCooldown(user)) {
            throw new BusinessException(msg("auth.verification.resendTooSoon"));
        }
        issueVerificationCode(user);
        userRepository.save(user);
    }

    private void issueVerificationCode(User user) {
        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        Instant now = Instant.now();
        user.setEmailVerificationCodeHash(passwordEncoder.encode(code));
        user.setEmailVerificationExpiresAt(now.plus(VERIFICATION_CODE_TTL));
        user.setEmailVerificationSentAt(now);
        user.setEmailVerificationAttempts(0);

        if (logVerificationCode) {
            // Sadece local geliştirme için: mail ayarı yokken kodu konsola yazar, mail göndermez
            logger.warn("[DEV] E-posta doğrulama kodu {} için: {}", user.getEmail(), code);
            return;
        }
        String subject = msg("email.verification.subject");
        String body = msg("email.verification.body")
                .replace("{CODE}", code)
                .replace("{MINUTES}", String.valueOf(VERIFICATION_CODE_TTL.toMinutes()));
        emailService.send(user.getEmail(), subject, body);
    }

    private boolean isInResendCooldown(User user) {
        Instant sentAt = user.getEmailVerificationSentAt();
        return sentAt != null && Instant.now().isBefore(sentAt.plus(RESEND_COOLDOWN));
    }

    private void clearVerificationCode(User user) {
        user.setEmailVerificationCodeHash(null);
        user.setEmailVerificationExpiresAt(null);
        user.setEmailVerificationSentAt(null);
        user.setEmailVerificationAttempts(null);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthorizationException(msg("user.email.notfound")));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new AuthorizationException(msg("auth.invalid.credentials"));
        }
        if (!user.isEmailVerified()) {
            if (emailVerificationEnabled) {
                throw new AuthorizationException(msg("auth.email.notVerified"));
            }
            // Doğrulama kapalıyken, doğrulama açık olduğu dönemde kayıt olup kod alamamış
            // kullanıcılar kilitli kalmasın: şifresi doğru olan kullanıcı doğrulanmış sayılır.
            user.setEmailVerified(true);
            clearVerificationCode(user);
            userRepository.save(user);
        }
        List<String> roles = resolveRoles(user);
        String access = jwtService.generateAccessToken(user.getEmail(), roles, user.getId());
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(access, refresh, "Bearer", jwtService.extractExpiration(access).getTime());
    }

    /**
     * Kullanıcının veritabanındaki rollerini token'a yazılacak formata çevirir.
     * Herkes en az ROLE_USER alır; userRoles tablosunda ek rolü olanlar
     * (örn. "admin") ayrıca ROLE_ADMIN gibi alır.
     */
    private List<String> resolveRoles(User user) {
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_USER");
        if (user.getUserRoles() != null) {
            for (UserRole userRole : user.getUserRoles()) {
                if (userRole.getRole() == null) {
                    continue;
                }
                String authority;
                try {
                    authority = userRole.getRole().getAuthority();
                } catch (NullPointerException e) {
                    // Adı boş bir rol kaydı login'i bozmasın
                    continue;
                }
                if (authority == null || authority.isBlank()) {
                    continue;
                }
                String role = "ROLE_" + authority.toUpperCase(Locale.ROOT);
                if (!roles.contains(role)) {
                    roles.add(role);
                }
            }
        }
        return roles;
    }

    @Override
    @Transactional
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
        List<String> roles = resolveRoles(user);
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
        // Sıfırlama linki e-postaya gittiği için e-postanın sahibi olduğu kanıtlanmış olur
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            clearVerificationCode(user);
        }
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
