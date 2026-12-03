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
                .descripcion("Zapatilla deportiva ligera con amortiguación de espuma reactiva y suela de caucho antideslizante. Pensada para tu carrera diaria, el gimnasio o el uso casual.")
                .descripcionCorta("Zapatilla ligera de running con amortiguación.")
                .categoria(calzado)
                .precio(new BigDecimal("49990.00"))
                .stock(25)
                .stockCritico(5)
                .urlImagen("https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse4.mm.bing.net%2Fth%2Fid%2FOIP.riNF-o05orDIqbOdNarJGwHaHa%3Fr%3D0%26pid%3DApi&f=1&ipt=f71b4017752ea36deaf6a56d3984196563b0ccd82866d6d66dafe770edd7e570&ipo=images")
                .altImagen("Zapatilla Runner Pro - vista principal")
                .rating(4.8)
                .resenas(120)
                .tallas("38,39,40,41,42,43,44")
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("POL-AIR-02")
                .nombre("Polera Deportiva Air")
                .descripcion("Polera de corte deportivo con tela transpirable de secado rápido. Ideal para entrenar, correr o llevar un estilo casual fresco durante todo el día.")
                .descripcionCorta("Polera transpirable de corte deportivo.")
                .categoria(ropa)
                .precio(new BigDecimal("24990.00"))
                .precioOferta(new BigDecimal("19990.00"))
                .stock(18)
                .stockCritico(5)
                .urlImagen("https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse2.mm.bing.net%2Fth%2Fid%2FOIP.8Qxt_8PojP1zTjAG55KxoAHaHa%3Fr%3D0%26pid%3DApi&f=1&ipt=d9d9c64df9ecf0d4679624b157fcaa654f382710af68c11ba6ef5820301b2e35&ipo=images")
                .altImagen("Polera Deportiva Air - vista principal")
                .rating(4.6)
                .resenas(85)
                .tallas("S,M,L,XL,XXL")
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("ANI-CAL-03")
                .nombre("Anillas de Gimnasia")
                .descripcion("Anillas de calistenia con correas ajustables y goma reforzada. Perfectas para dominadas, fondos y el desarrollo de fuerza y equilibrio con tu propio peso corporal.")
                .descripcionCorta("Anillas de calistenia con correas ajustables.")
                .categoria(accesorios)
                .precio(new BigDecimal("19990.00"))
                .stock(30)
                .stockCritico(5)
                .urlImagen("https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2F4.bp.blogspot.com%2F-Xzh8TNAqfbE%2FW7h_JGC9c6I%2FAAAAAAAATUU%2F1_dpqIKQOKkG74KhSrzbTrweOvohdrZqgCK4BGAYYCw%2Fs1600%2Fvlcsnap-2018-10-05-09h20m18s940.jpg&f=1&nofb=1&ipt=9b230fb075939bed8afc33a08438c8ee22239494a3870978a9f18ee33890485c")
                .altImagen("Anillas de Gimnasia - uso en entrenamiento")
                .rating(4.9)
                .resenas(210)
                .activo(true)
                .build());

        productoRepository.save(Producto.builder()
                .codigo("MAN-AJU-04")
                .nombre("Mancuernas Ajustables")
                .descripcion("Par de mancuernas con sistema de ajuste rápido de peso. Cambia la carga en segundos y entrena todo el cuerpo en casa sin ocupar espacio con un set completo de discos.")
                .descripcionCorta("Par de mancuernas con ajuste rápido de peso.")
                .categoria(accesorios)
                .precio(new BigDecimal("29990.00"))
                .precioOferta(new BigDecimal("24990.00"))
                .stock(15)
                .stockCritico(5)
                .urlImagen("https://external-content.duckduckgo.com/iu/?u=https%3A%2F%2Ftse4.mm.bing.net%2Fth%2Fid%2FOIP.9rfrzHHHJWw8N6SGX7SNAQHaHa%3Fr%3D0%26pid%3DApi&f=1&ipt=339d641f1fd946dceabae577c80acfd12dca738cdec692fa23317daee19d72c7&ipo=images")
                .altImagen("Mancuernas Ajustables - vista principal")
                .rating(4.7)
                .resenas(163)
                .activo(true)
                .build());

        log.info("Catálogo demo creado con 3 categorías y 4 productos");
    }
}

