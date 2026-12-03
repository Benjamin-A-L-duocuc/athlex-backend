package com.athlex.backend.dto.boleta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.athlex.backend.model.Boleta;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,
        Long usuarioId,
        String clienteNombre,
        String clienteCorreo,
        List<DetalleBoletaResponse> detalles) {

    public static BoletaResponse from(Boleta boleta) {
        return new BoletaResponse(
                boleta.getId(),
                boleta.getFecha(),
                boleta.getEstado().name(),
                boleta.getTotal(),
                boleta.getUsuario().getId(),
                boleta.getUsuario().getNombre(),
                boleta.getUsuario().getCorreo(),
                boleta.getDetalles().stream().map(DetalleBoletaResponse::from).toList());
    }
}
