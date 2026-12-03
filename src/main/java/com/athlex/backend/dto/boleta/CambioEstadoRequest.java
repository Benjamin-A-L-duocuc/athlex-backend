package com.athlex.backend.dto.boleta;

import com.athlex.backend.model.EstadoBoleta;

import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoBoleta estado) {
}
