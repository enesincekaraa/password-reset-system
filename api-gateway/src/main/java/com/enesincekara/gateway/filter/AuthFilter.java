package com.enesincekara.gateway.filter;

import com.enesincekara.gateway.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/*
 * AbstractGatewayFilterFactory → Spring Cloud Gateway'in
 * filter fabrikası. Biz bu sınıfı extend edince
 * application.yml'de "AuthFilter" olarak kullanabiliyoruz.
 *
 * application.yml'de şunu yazdık:
 * filters:
 *   - AuthFilter   ← bu sınıfın adı
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AuthFilter extends
        AbstractGatewayFilterFactory<AuthFilter.Config> {

    private final JwtUtil jwtUtil;

    public AuthFilter() {
        super(Config.class);
        this.jwtUtil = null;
    }

    /*
     * Config sınıfı → filter'a parametre geçmek için.
     * Şu an parametre kullanmıyoruz ama
     * AbstractGatewayFilterFactory zorunlu kılıyor.
     */
    public static class Config {
    }

    @Override
    public GatewayFilter apply(Config config) {

        /*
         * Lambda ile GatewayFilter döndürüyoruz.
         * exchange → gelen istek ve gönderilecek cevap
         * chain    → sonraki filter'a veya servise geç
         */
        return (exchange, chain) -> {

            String path = exchange.getRequest()
                    .getURI().getPath();

            log.info("Gelen istek: {}", path);

            /*
             * Authorization header'ını al.
             * Format: "Bearer eyJhbGci..."
             *
             * getFirst() → ilk değeri al
             * Header yoksa null döner.
             */
            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            /*
             * Header yok veya "Bearer " ile başlamıyor.
             * 401 Unauthorized döner.
             */
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Token bulunamadı: {}", path);
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            /*
             * "Bearer " kısmını at, sadece token'ı al.
             * "Bearer eyJhbGci..." → "eyJhbGci..."
             */
            String token = authHeader.substring(7);

            /*
             * Token geçerli mi?
             * Süresi dolmuş mu? İmza yanlış mı?
             */
            if (!jwtUtil.isTokenValid(token)) {
                log.warn("Geçersiz token: {}", path);
                return onError(exchange, HttpStatus.UNAUTHORIZED);
            }

            /*
             * Token geçerli!
             * userId ve email'i header'a ekle.
             *
             * Neden header'a ekliyoruz?
             * Servisler her seferinde token parse etmek
             * zorunda kalmasın. Gateway bir kere kontrol etti,
             * servisler güvenle X-User-Id'ye bakabilir.
             *
             * mutate() → isteği değiştirmek için kopyasını al
             * header() → yeni header ekle
             * build()  → yeni isteği oluştur
             */
            String userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);

            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(exchange.getRequest().mutate()
                            .header("X-User-Id", userId)
                            .header("X-User-Email", email)
                            .build())
                    .build();

            log.info("Token doğrulandı, userId: {}", userId);

            /*
             * chain.filter() → sonraki adıma geç.
             * Yani isteği servise ilet.
             */
            return chain.filter(modifiedExchange);
        };
    }

    /*
     * Hata durumunda 401 döndür ve isteği durdur.
     *
     * setComplete() → response'u kapat, başka bir şey yazma.
     * Mono.empty()  → reactive dünyada "bitti" demek.
     */
    private Mono<Void> onError(
            ServerWebExchange exchange,
            HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}