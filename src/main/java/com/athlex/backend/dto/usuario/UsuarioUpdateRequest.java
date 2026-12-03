package com.athlex.backend.dto.usuario;

import com.athlex.backend.model.Rol;

public record UsuarioUpdateRequest(
        Rol rol,
        Boolean activo) {
}
