package com.juniorscenter.minikadimlar.core.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    @Value("${jwt.secret-key}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    @Value("${jwt.password-reset-expiration:900000}")
    private long passwordResetExpiration;

    public String generateToken(String email, List<String> roles){
        return generateAccessToken(email, roles);
    }

    public List<String> extractRoles(String token){
        @SuppressWarnings("unchecked")
        List<String> roles = getClaimsFromToken(token).get("roles", List.class);
        return roles;
    }

    public Boolean validateToken(String token,String email){
        return email.equals(extractEmail(token)) && !isTokenExpired(token);
    }

    public boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    public String extractEmail(String token){
        return getClaimsFromToken(token).getSubject();
    }

    public Date extractExpiration(String token){
        return getClaimsFromToken(token).getExpiration();
    }

    public Claims getClaimsFromToken(String token){
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
    }

    public String createToken(Map<String,Object> claims,String email){
        return createToken(claims, email, expiration);
    }

    public String createToken(Map<String,Object> claims,String email,long ttlMillis){
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date(now))
                .expiration(new Date(now + ttlMillis))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
    }

    public SecretKey getSigningKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String email, List<String> roles){
        return generateAccessToken(email, roles, null);
    }

    public String generateAccessToken(String email, List<String> roles, Long userId){
        Map<String,Object> claims = new HashMap<>();
        claims.put("roles",roles);
        claims.put("tokenType","access");
        if (userId != null) {
            claims.put("userId", userId);
        }
        return createToken(claims, email, expiration);
    }

    public String generateRefreshToken(String email){
        Map<String,Object> claims = new HashMap<>();
        claims.put("tokenType","refresh");
        return createToken(claims, email, refreshExpiration);
    }

    public boolean validateRefreshToken(String token, String email){
        Claims claims = getClaimsFromToken(token);
        String type = claims.get("tokenType", String.class);
        return "refresh".equals(type)
                && email.equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }

    public String generatePasswordResetToken(String email){
        Map<String, Object> claims = new HashMap<>();
        claims.put("tokenType", "password-reset");
        return createToken(claims, email, passwordResetExpiration);
    }

    public boolean validatePasswordResetToken(String token, String email){
        Claims claims = getClaimsFromToken(token);
        String type = claims.get("tokenType", String.class);
        return "password-reset".equals(type)
                && email.equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }

}