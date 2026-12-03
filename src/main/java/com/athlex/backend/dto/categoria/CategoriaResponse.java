package com.athlex.backend.dto.categoria;

import com.athlex.backend.model.Categoria;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion) {

    public static CategoriaResponse from(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion());
    }
}
