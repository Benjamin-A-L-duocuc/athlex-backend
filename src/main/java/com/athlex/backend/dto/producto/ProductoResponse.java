package com.athlex.backend.dto.producto;

import java.math.BigDecimal;

import com.athlex.backend.model.Producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String descripcionCorta,
        Long categoriaId,
        String categoriaNombre,
        BigDecimal precio,
        BigDecimal precioOferta,
        Integer stock,
        Integer stockCritico,
        String urlImagen,
        String altImagen,
        String tallas,
        Double rating,
        Integer resenas,
        Boolean activo) {

    public static ProductoResponse from(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getDescripcionCorta(),
                producto.getCategoria() != null ? producto.getCategoria().getId() : null,
                producto.getCategoria() != null ? producto.getCategoria().getNombre() : null,
                producto.getPrecio(),
                producto.getPrecioOferta(),
                producto.getStock(),
                producto.getStockCritico(),
                producto.getUrlImagen(),
                producto.getAltImagen(),
                producto.getTallas(),
                producto.getRating(),
                producto.getResenas(),
                producto.getActivo());
    }
}
