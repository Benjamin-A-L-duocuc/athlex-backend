package com.athlex.backend.dto.boleta;

import java.math.BigDecimal;

import com.athlex.backend.model.DetalleBoleta;

public record DetalleBoletaResponse(
        Long productoId,
        String codigo,
        String nombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static DetalleBoletaResponse from(DetalleBoleta detalle) {
        return new DetalleBoletaResponse(
                detalle.getProducto().getId(),
                detalle.getProducto().getCodigo(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal());
    }
}
