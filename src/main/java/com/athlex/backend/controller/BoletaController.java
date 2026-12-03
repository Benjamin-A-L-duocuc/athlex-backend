package com.athlex.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.athlex.backend.dto.boleta.BoletaRequest;
import com.athlex.backend.dto.boleta.BoletaResponse;
import com.athlex.backend.dto.boleta.CambioEstadoRequest;
import com.athlex.backend.service.BoletaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Registro de compras y gestión de pedidos")
public class BoletaController {

    private final BoletaService boletaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN')")
    @Operation(summary = "Registra una compra para el usuario autenticado")
    public BoletaResponse crear(Authentication authentication, @Valid @RequestBody BoletaRequest request) {
        return boletaService.crear(authentication.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Lista las boletas (el cliente ve solo las propias; admin/vendedor ven todas)")
    public List<BoletaResponse> listar(Authentication authentication) {
        return boletaService.listar(authentication.getName());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene el detalle de una boleta")
    public BoletaResponse obtener(@PathVariable Long id, Authentication authentication) {
        return boletaService.obtener(id, authentication.getName());
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambia el estado de una boleta (solo ADMIN)")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        return boletaService.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina una boleta (solo ADMIN)")
    public void eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
    }
}
