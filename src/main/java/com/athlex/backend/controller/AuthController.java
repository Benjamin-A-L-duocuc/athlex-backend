package com.athlex.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.athlex.backend.dto.auth.AuthResponse;
import com.athlex.backend.dto.auth.LoginRequest;
import com.athlex.backend.dto.auth.RegisterRequest;
import com.athlex.backend.dto.usuario.UsuarioResponse;
import com.athlex.backend.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login, registro y gestión de la sesión con JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y entrega un token JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un nuevo cliente")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Devuelve los datos del usuario autenticado")
    public UsuarioResponse me(Authentication authentication) {
        return authService.obtenerPorCorreo(authentication.getName());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el token JWT del usuario autenticado")
    public AuthResponse refresh(Authentication authentication) {
        return authService.refrescar(authentication.getName());
    }
}
