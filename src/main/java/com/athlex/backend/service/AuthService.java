package com.athlex.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.athlex.backend.dto.auth.AuthResponse;
import com.athlex.backend.dto.auth.LoginRequest;
import com.athlex.backend.dto.auth.RegisterRequest;
import com.athlex.backend.dto.usuario.UsuarioResponse;
import com.athlex.backend.exception.ApiException;
import com.athlex.backend.model.Rol;
import com.athlex.backend.model.Usuario;
import com.athlex.backend.repository.UsuarioRepository;
import com.athlex.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(request.correo()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta está deshabilitada");
        }

        if (!passwordEncoder.matches(request.clave(), usuario.getClave())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }

        return AuthResponse.of(usuario, jwtService.generarToken(usuario));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String correo = normalizar(request.correo());

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.nombre().trim())
                .correo(correo)
                .clave(passwordEncoder.encode(request.clave()))
                .rut(request.rut())
                .direccion(request.direccion())
                .rol(Rol.CLIENTE)
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        return AuthResponse.of(guardado, jwtService.generarToken(guardado));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return UsuarioResponse.from(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse refrescar(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizar(correo))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión no válida"));
        return AuthResponse.of(usuario, jwtService.generarToken(usuario));
    }

    private String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
