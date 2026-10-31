package com.juniorscenter.minikadimlar.service.dtos.responses.auth;

/**
 * Kayıt cevabı. Geriye dönük uyumludur:
 * - E-posta doğrulama KAPALIYKEN (varsayılan): eski cevaptaki accessToken, refreshToken,
 *   tokenType ve expiresIn alanları dolu gelir, verificationRequired=false olur.
 *   Eski mobil sürüm hiçbir değişiklik olmadan çalışmaya devam eder.
 * - E-posta doğrulama AÇIKKEN: token alanları null gelir, verificationRequired=true olur;
 *   kullanıcı /api/auth/verify-email ile kodu doğruladığında token alır.
 */
public record RegisterResponse(
        String email,
        boolean verificationRequired,
        Long codeExpiresInSeconds,
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {
    public static RegisterResponse verificationRequired(String email, long codeExpiresInSeconds) {
        return new RegisterResponse(email, true, codeExpiresInSeconds, null, null, null, null);
    }

    public static RegisterResponse withTokens(String email, String accessToken, String refreshToken, long expiresIn) {
        return new RegisterResponse(email, false, null, accessToken, refreshToken, "Bearer", expiresIn);
    }
}
