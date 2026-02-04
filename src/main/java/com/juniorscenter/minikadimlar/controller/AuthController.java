package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.AuthService;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RefreshTokenRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ChangePasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.AuthResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.ok(authService.register(request));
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

    @GetMapping(value = "/reset-password-link", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> resetPasswordLink(@RequestParam String token) {
        String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
        String deepLink = "minikadimlar://reset-password?token=" + encodedToken;

        String html = "<!doctype html>"
                + "<html lang=\"en\">"
                + "<head>"
                + "<meta charset=\"utf-8\"/>"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>"
                + "<title>Reset Password</title>"
                + "</head>"
                + "<body style=\"font-family:Arial, sans-serif; padding:24px;\">"
                + "<h2>Open MinikAdimlar</h2>"
                + "<p>If the app is installed, it should open automatically.</p>"
                + "<p><a href=\"" + deepLink + "\" style=\"display:inline-block;padding:10px 16px;background:#111;color:#fff;text-decoration:none;border-radius:8px;\">Open App</a></p>"
                + "<p>If nothing happens, copy the token from the email and paste it into the app.</p>"
                + "<script>window.location.href='" + deepLink + "';</script>"
                + "</body></html>";

        return ResponseEntity.ok(html);
    }
}
