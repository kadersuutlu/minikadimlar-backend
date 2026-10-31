package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.auth.LoginRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.RegisterRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ForgotPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResetPasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ChangePasswordRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.ResendVerificationCodeRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.auth.VerifyEmailRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.AuthResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.auth.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
    AuthResponse verifyEmail(VerifyEmailRequest request);
    void resendVerificationCode(ResendVerificationCodeRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(String refreshToken);
    void forgotPassword(ForgotPasswordRequest request);
    String forgotPasswordToken(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    void changePassword(ChangePasswordRequest request);
    void deleteAccount();
}
