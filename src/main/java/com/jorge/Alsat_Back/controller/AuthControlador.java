package com.jorge.Alsat_Back.controller;

import com.jorge.Alsat_Back.dto.*;
import com.jorge.Alsat_Back.service.IAuthServicio;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthControlador {

    private final IAuthServicio authServicio;

    // POST /auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            String ip = obtenerIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            AuthResponse response = authServicio.login(request, ip, userAgent);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // POST /auth/registro
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody RegistroRequest request, HttpServletRequest httpRequest) {
        try {
            String ip = obtenerIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            AuthResponse response = authServicio.registro(request, ip, userAgent);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // POST /auth/google
    @PostMapping("/google")
    public ResponseEntity<?> loginGoogle(@RequestBody GoogleLoginRequest request, HttpServletRequest httpRequest) {
        try {
            String ip = obtenerIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            AuthResponse response = authServicio.loginGoogle(request, ip, userAgent);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // POST /auth/refresh
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request, HttpServletRequest httpRequest) {
        try {
            String ip = obtenerIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            AuthResponse response = authServicio.refrescarToken(request.getTokenRefresco(), ip, userAgent);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // POST /auth/logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshRequest request) {
        try {
            authServicio.cerrarSesion(request.getTokenRefresco());
            return ResponseEntity.ok(Map.of("mensaje", "Sesión cerrada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Obtener IP real (soporta proxies)
    private String obtenerIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
