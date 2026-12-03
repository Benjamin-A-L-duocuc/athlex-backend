package com.athlex.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.athlex.backend.dto.boleta.BoletaRequest;
import com.athlex.backend.dto.boleta.BoletaResponse;
import com.athlex.backend.dto.boleta.ItemBoletaRequest;
import com.athlex.backend.exception.ApiException;
import com.athlex.backend.model.Boleta;
import com.athlex.backend.model.DetalleBoleta;
import com.athlex.backend.model.EstadoBoleta;
import com.athlex.backend.model.Producto;
import com.athlex.backend.model.Rol;
import com.athlex.backend.model.Usuario;
import com.athlex.backend.repository.BoletaRepository;
import com.athlex.backend.repository.ProductoRepository;
import com.athlex.backend.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public BoletaResponse crear(String correo, BoletaRequest request) {
        Usuario usuario = usuarioPorCorreo(correo);

        Boleta boleta = Boleta.builder()
                .fecha(LocalDateTime.now())
                .usuario(usuario)
                .estado(EstadoBoleta.PENDIENTE)
                .total(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (ItemBoletaRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Producto no encontrado con id " + item.productoId()));

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "El producto " + producto.getNombre() + " no está disponible");
            }

            if (producto.getStock() < item.cantidad()) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Stock insuficiente para " + producto.getNombre() + " (disponible: " + producto.getStock() + ")");
            }

            BigDecimal precioUnitario = producto.getPrecioOferta() != null
                    ? producto.getPrecioOferta()
                    : producto.getPrecio();
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.cantidad()));

            DetalleBoleta detalle = DetalleBoleta.builder()
                    .boleta(boleta)
                    .producto(producto)
                    .cantidad(item.cantidad())
                    .precioUnitario(precioUnitario)
                    .subtotal(subtotal)
                    .build();

            boleta.getDetalles().add(detalle);

            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);

            total = total.add(subtotal);
        }

        boleta.setTotal(total);
        return BoletaResponse.from(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar(String correo) {
        Usuario usuario = usuarioPorCorreo(correo);
        List<Boleta> boletas = usuario.getRol() == Rol.CLIENTE
                ? boletaRepository.findByUsuarioId(usuario.getId())
                : boletaRepository.findAll();

        return boletas.stream()
                .sorted(Comparator.comparing(Boleta::getFecha).reversed())
                .map(BoletaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, String correo) {
        Boleta boleta = buscar(id);
        Usuario usuario = usuarioPorCorreo(correo);

        if (usuario.getRol() == Rol.CLIENTE && !boleta.getUsuario().getId().equals(usuario.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No puedes ver una boleta de otro cliente");
        }

        return BoletaResponse.from(boleta);
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta estado) {
        Boleta boleta = buscar(id);
        boleta.setEstado(estado);
        return BoletaResponse.from(boletaRepository.save(boleta));
    }

    @Transactional
    public void eliminar(Long id) {
        boletaRepository.delete(buscar(id));
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Boleta no encontrada con id " + id));
    }

    private Usuario usuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado"));
    }
}
