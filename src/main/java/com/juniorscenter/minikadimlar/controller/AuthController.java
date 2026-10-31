package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.concretes.ResetPasswordLinkPageRenderer;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RefreshTokenRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ChangePasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResendVerificationCodeRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.VerifyEmailRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.AuthResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.RegisterResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.ForgotPasswordTokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final ResetPasswordLinkPageRenderer resetPasswordLinkPageRenderer;

    public AuthController(AuthService authService, ResetPasswordLinkPageRenderer resetPasswordLinkPageRenderer) {
        this.authService = authService;
        this.resetPasswordLinkPageRenderer = resetPasswordLinkPageRenderer;
    }

    /**
     * E-posta doğrulama kapalıyken cevap, eski mobil sürümün beklediği AuthResponse formatıyla
     * birebir aynıdır. Açıkken RegisterResponse (verificationRequired=true) döner.
     */
    @PostMapping("/register")
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterRequest request){
        RegisterResponse response = authService.register(request);
        if (!response.verificationRequired()) {
            return ResponseEntity.ok(new AuthResponse(
                    response.accessToken(),
                    response.refreshToken(),
                    response.tokenType(),
                    response.expiresIn()));
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<AuthResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request){
        return ResponseEntity.ok(authService.verifyEmail(request));
    }

    @PostMapping("/resend-verification-code")
    public ResponseEntity<Void> resendVerificationCode(@Valid @RequestBody ResendVerificationCodeRequest request){
        authService.resendVerificationCode(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request){
        return ResponseEntity.ok(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request){
        authService.forgotPassword(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/forgot-password-token")
    public ResponseEntity<ForgotPasswordTokenResponse> forgotPasswordToken(@Valid @RequestBody ForgotPasswordRequest request){
        String token = authService.forgotPasswordToken(request);
        return ResponseEntity.ok(new ForgotPasswordTokenResponse(token));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/account")
    public ResponseEntity<Void> deleteAccount() {
        authService.deleteAccount();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping(value = "/reset-password-link", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> resetPasswordLink(@RequestParam(required = false) String token, Locale locale) throws IOException {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(resetPasswordLinkPageRenderer.render(locale));
    }

}