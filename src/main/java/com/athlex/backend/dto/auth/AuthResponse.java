package com.athlex.backend.dto.auth;

import com.athlex.backend.model.Usuario;

public record AuthResponse(
        String token,
        String tipo,
        Long id,
        String nombre,
        String correo,
        String rol) {

    public static AuthResponse of(Usuario usuario, String token) {
        return new AuthResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().name());
    }
}
