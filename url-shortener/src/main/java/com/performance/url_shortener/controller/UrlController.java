package com.performance.url_shortener.controller;

import com.performance.url_shortener.service.UrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UrlController {
    private final UrlService service;

    @PostMapping("/shorten")
    public String shorten(@RequestBody Map<String, String> request) {
        // Cambiamos el puerto aquí también para que coincida con el 9999
        return "http://localhost:9999/api/v1/" + service.shortenUrl(request.get("url"));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = service.getOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}
