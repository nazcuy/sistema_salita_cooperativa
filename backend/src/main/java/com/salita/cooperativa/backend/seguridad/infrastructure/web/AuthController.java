package com.salita.cooperativa.backend.seguridad.infrastructure.web;

import com.salita.cooperativa.backend.seguridad.application.AuthService;
import com.salita.cooperativa.backend.seguridad.application.dto.LoginRequest;
import com.salita.cooperativa.backend.seguridad.application.dto.LoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                authService.iniciarSesion(request)
        );
    }
}