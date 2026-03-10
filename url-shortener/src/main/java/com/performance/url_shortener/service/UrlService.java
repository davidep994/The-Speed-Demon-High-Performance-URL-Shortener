package com.performance.url_shortener.service;

import com.performance.url_shortener.model.UrlMapping;
import com.performance.url_shortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository repository;
    private final RedisTemplate<String, Object> redisTemplate;

    // Prefijo para no mezclar datos en Redis
    private static final String REDIS_PREFIX = "URL:";

    public String shortenUrl(String originalUrl) {
        UrlMapping mapping = repository.save(new UrlMapping(null, originalUrl, null, LocalDateTime.now()));

        // Convertimos el ID (ej: 1024) en un código Base62 (ej: "gW")
        String shortCode = encodeBase62(mapping.getId());
        mapping.setShortCode(shortCode);

        repository.save(mapping); // Actualizamos con el código
        return shortCode;
    }

    public String getOriginalUrl(String shortCode) {
        // 1. Intentamos leer de REDIS (Caché)
        String cachedUrl = (String) redisTemplate.opsForValue().get(REDIS_PREFIX + shortCode);
        if (cachedUrl != null) {
            System.out.println("⚡ ¡Caché Hit! Recuperado de Redis");
            return cachedUrl;
        }

        // 2. Si no está, vamos a POSTGRES (Lento)
        System.out.println("🐢 ¡Caché Miss! Buscando en PostgreSQL");
        return repository.findByShortCode(shortCode)
                .map(url -> {
                    // 3. ¡Lo guardamos en Redis para la próxima vez!
                    redisTemplate.opsForValue().set(REDIS_PREFIX + shortCode, url.getOriginalUrl(), Duration.ofHours(24));
                    return url.getOriginalUrl();
                })
                .orElseThrow(() -> new RuntimeException("URL no encontrada"));
    }

    private String encodeBase62(Long id) {
        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            sb.append(characters.charAt((int) (id % 62)));
            id /= 62;
        }
        return sb.reverse().toString();
    }
}
