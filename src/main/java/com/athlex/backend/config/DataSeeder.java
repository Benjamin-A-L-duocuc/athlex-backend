package com.athlex.backend.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.athlex.backend.model.Categoria;
import com.athlex.backend.model.Producto;
import com.athlex.backend.model.Rol;
import com.athlex.backend.model.Usuario;
import com.athlex.backend.repository.CategoriaRepository;
import com.athlex.backend.repository.ProductoRepository;
import com.athlex.backend.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        sembrarUsuarios();
        sembrarCatalogo();
    }

    private void sembrarUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }

        usuarioRepository.save(Usuario.builder()
                .nombre("Admin Athlex")
                .correo("admin@duoc.cl")
                .clave(passwordEncoder.encode("admin123"))
                .rol(Rol.ADMIN)
                .activo(true)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Vendedor Athlex")
                .correo("vendedor@duoc.cl")
                .clave(passwordEncoder.encode("vendedor1"))
                .rol(Rol.VENDEDOR)
                .activo(true)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nombre("Jonathan")
                .correo("cliente@duoc.cl")
                .clave(passwordEncoder.encode("client1"))
                .direccion("Av. Siempre Viva 742, Santiago")
                .rol(Rol.CLIENTE)
                .activo(true)
                .build());

        log.info("Usuarios demo creados: admin@duoc.cl, vendedor@duoc.cl, cliente@duoc.cl");
    }

    private void sembrarCatalogo() {
        if (categoriaRepository.count() > 0 || productoRepository.count() > 0) {
            return;
        }

        Categoria calzado = categoriaRepository.save(Categoria.builder()
                .nombre("Calzado")
                .descripcion("Zapatillas y calzado deportivo")
                .build());

        Categoria ropa = categoriaRepository.save(Categoria.builder()
                .nombre("Ropa")
                .descripcion("Poleras, shorts y ropa de entrenamiento")
                .build());

        Categoria accesorios = categoriaRepository.save(Categoria.builder()
                .nombre("Accesorios")
                .descripcion("Equipamiento y accesorios para entrenar")
                .build());

        productoRepository.save(Producto.builder()
                .codigo("ZAP-RUN-01")
                .nombre("Zapatilla Runner Pro")
                .descripcion("Zapatilla deportiva ligera con amortiguación de espuma reactiva y suela antideslizante.")
                .descripcionCorta("Zapatilla ligera de running con amortiguación.")
                .categoria(calzado)
                .precio(new BigDecimal("49990.00"))
                .stock(25)
                .stockCritico(5)
                .urlImagen("https://picsum.photos/seed/athlex-zap/600/400")
                .altImagen("Zapatilla Runner Pro")
                .rating(4.8)
                .resenas(120)
                .tallas("38,39,40,41,42,43,44")
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("POL-AIR-02")
                .nombre("Polera Deportiva Air")
                .descripcion("Polera de corte deportivo con tela transpirable de secado rápido.")
                .descripcionCorta("Polera transpirable de corte deportivo.")
                .categoria(ropa)
                .precio(new BigDecimal("24990.00"))
                .precioOferta(new BigDecimal("19990.00"))
                .stock(18)
                .stockCritico(5)
                .urlImagen("https://picsum.photos/seed/athlex-pol/600/400")
                .altImagen("Polera Deportiva Air")
                .rating(4.6)
                .resenas(85)
                .tallas("S,M,L,XL,XXL")
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("ANI-CAL-03")
                .nombre("Anillas de Gimnasia")
                .descripcion("Anillas de calistenia con correas ajustables y goma reforzada.")
                .descripcionCorta("Anillas de calistenia con correas ajustables.")
                .categoria(accesorios)
                .precio(new BigDecimal("19990.00"))
                .stock(30)
                .stockCritico(5)
                .urlImagen("https://picsum.photos/seed/athlex-ani/600/400")
                .altImagen("Anillas de Gimnasia")
                .rating(4.9)
                .resenas(210)
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("MAN-AJU-04")
                .nombre("Mancuernas Ajustables")
                .descripcion("Par de mancuernas con sistema de ajuste rápido de peso.")
                .descripcionCorta("Par de mancuernas con ajuste rápido de peso.")
                .categoria(accesorios)
                .precio(new BigDecimal("29990.00"))
                .precioOferta(new BigDecimal("24990.00"))
                .stock(15)
                .stockCritico(5)
                .urlImagen("https://picsum.photos/seed/athlex-man/600/400")
                .altImagen("Mancuernas Ajustables")
                .rating(4.7)
                .resenas(163)
                .activo(true)
                .build());

        log.info("Catálogo demo creado con 3 categorías y 4 productos");
    }
}

