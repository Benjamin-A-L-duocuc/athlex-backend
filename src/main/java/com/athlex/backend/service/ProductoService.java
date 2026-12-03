package com.athlex.backend.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.athlex.backend.dto.producto.ProductoRequest;
import com.athlex.backend.dto.producto.ProductoResponse;
import com.athlex.backend.exception.ApiException;
import com.athlex.backend.model.Categoria;
import com.athlex.backend.model.Producto;
import com.athlex.backend.repository.CategoriaRepository;
import com.athlex.backend.repository.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos(String buscar, Long categoriaId, Boolean soloOfertas) {
        return productoRepository.findByActivoTrue().stream()
                .filter(producto -> coincide(producto, buscar))
                .filter(producto -> categoriaId == null
                        || (producto.getCategoria() != null && categoriaId.equals(producto.getCategoria().getId())))
                .filter(producto -> !Boolean.TRUE.equals(soloOfertas) || producto.getPrecioOferta() != null)
                .sorted(Comparator.comparing(Producto::getId))
                .map(ProductoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {
        return productoRepository.findAll().stream()
                .sorted(Comparator.comparing(Producto::getId))
                .map(ProductoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigo = request.codigo().trim();

        if (productoRepository.existsByCodigo(codigo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }

        Producto producto = Producto.builder()
                .codigo(codigo)
                .build();

        aplicarDatos(producto, request);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String codigo = request.codigo().trim();

        if (!producto.getCodigo().equals(codigo) && productoRepository.existsByCodigo(codigo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }

        producto.setCodigo(codigo);
        aplicarDatos(producto, request);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public void desactivar(Long id) {
        Producto producto = buscar(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    @Transactional(readOnly = true)
    public Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado con id " + id));
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion());
        producto.setDescripcionCorta(request.descripcionCorta());
        producto.setCategoria(categoria);
        producto.setPrecio(request.precio());
        producto.setPrecioOferta(request.precioOferta());
        producto.setStock(request.stock());
        producto.setStockCritico(request.stockCritico() != null ? request.stockCritico() : 5);
        producto.setUrlImagen(request.urlImagen());
        producto.setAltImagen(request.altImagen());
        producto.setTallas(request.tallas());
        producto.setRating(request.rating() != null ? request.rating() : 0.0);
        producto.setResenas(request.resenas() != null ? request.resenas() : 0);
        producto.setActivo(request.activo() != null ? request.activo() : true);
    }

    private boolean coincide(Producto producto, String buscar) {
        if (buscar == null || buscar.isBlank()) {
            return true;
        }
        String texto = buscar.trim().toLowerCase();
        return producto.getNombre().toLowerCase().contains(texto)
                || producto.getCodigo().toLowerCase().contains(texto);
    }
}
