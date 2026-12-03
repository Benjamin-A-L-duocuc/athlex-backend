package com.athlex.backend.dto.usuario;

import com.athlex.backend.model.Usuario;

public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        String rut,
        String direccion,
        String rol,
        Boolean activo) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRut(),
                usuario.getDireccion(),
                usuario.getRol().name(),
                usuario.getActivo());
    }
}
