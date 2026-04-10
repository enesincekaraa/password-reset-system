package com.enesincekara.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;

/*
 * @Component → Spring bu sınıfı yönetir.
 * @Service ile aynı anlam ama convention olarak
 * yardımcı sınıflarda @Component kullanılır.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /*
     * Token geçerli mi?
     * Gateway sadece bunu kontrol ediyor.
     * Token geçerliyse isteği servise iletir.
     * Geçersizse 401 döner.
     */
    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /*
     * Token'dan userId'yi çıkar.
     * Servislere X-User-Id header'ı olarak ekleyeceğiz.
     * Böylece servisler token parse etmek zorunda kalmaz.
     * Sadece header'a bakarlar.
     */
    public String extractUserId(String token) {
        return extractClaims(token).getSubject();
    }

    /*
     * Token'dan email'i çıkar.
     * Servislere X-User-Email header'ı olarak ekleyeceğiz.
     */
    public String extractEmail(String token) {
        return extractClaims(token).get("email", String.class);
    }

    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}