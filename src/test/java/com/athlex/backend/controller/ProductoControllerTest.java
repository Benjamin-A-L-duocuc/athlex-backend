package com.athlex.backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listarProductosEsPublico() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").isNotEmpty());
    }

    @Test
    void crearProductoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("SIN-TOKEN")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeCrearProducto() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + token("cliente@duoc.cl", "client1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("CLI-01")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreaProducto() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + token("admin@duoc.cl", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson("ADM-01")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("ADM-01"));
    }

    private String token(String correo, String clave) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String productoJson(String codigo) {
        return "{\"codigo\":\"" + codigo + "\",\"nombre\":\"Producto Test\",\"descripcion\":\"Prueba\","
                + "\"categoriaId\":1,\"precio\":1000,\"stock\":5}";
    }
}
