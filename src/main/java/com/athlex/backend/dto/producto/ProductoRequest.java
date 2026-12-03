package com.athlex.backend.dto.producto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código admite hasta 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
        String nombre,

        @Size(max = 1000, message = "La descripción admite hasta 1000 caracteres")
        String descripcion,

        @Size(max = 250, message = "La descripción corta admite hasta 250 caracteres")
        String descripcionCorta,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        BigDecimal precio,

        @DecimalMin(value = "0.0", message = "El precio de oferta no puede ser negativo")
        BigDecimal precioOferta,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Min(value = 0, message = "El stock crítico no puede ser negativo")
        Integer stockCritico,

        @Size(max = 500, message = "La URL de imagen admite hasta 500 caracteres")
        String urlImagen,

        @Size(max = 200, message = "El texto alternativo admite hasta 200 caracteres")
        String altImagen,

        @Size(max = 200, message = "Las tallas admiten hasta 200 caracteres")
        String tallas,

        Double rating,

        Integer resenas,

        Boolean activo) {
}
