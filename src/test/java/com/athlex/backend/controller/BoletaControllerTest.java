package com.athlex.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class BoletaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void clienteCreaBoletaYSeDescuentaStock() throws Exception {
        int stockAntes = stockProducto(2);
        String cliente = token("cliente@duoc.cl", "client1");

        mockMvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":2,\"cantidad\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.detalles[0].cantidad").value(2))
                .andExpect(jsonPath("$.detalles[0].productoId").value(2));

        assertEquals(stockAntes - 2, stockProducto(2));
    }

    @Test
    void clienteListaSoloSusBoletas() throws Exception {
        String cliente = token("cliente@duoc.cl", "client1");
        crearBoleta(cliente);

        mockMvc.perform(get("/api/v1/boletas")
                        .header("Authorization", "Bearer " + cliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clienteCorreo").value("cliente@duoc.cl"));
    }

    @Test
    void vendedorListaBoletasPeroNoCreaProductos() throws Exception {
        String vendedor = token("vendedor@duoc.cl", "vendedor1");

        mockMvc.perform(get("/api/v1/boletas")
                        .header("Authorization", "Bearer " + vendedor))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + vendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"VEN-01\",\"nombre\":\"Producto Test\",\"categoriaId\":1,"
                                + "\"precio\":1000,\"stock\":5}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteNoPuedeCambiarEstado() throws Exception {
        String cliente = token("cliente@duoc.cl", "client1");
        Long boletaId = crearBoleta(cliente);

        mockMvc.perform(patch("/api/v1/boletas/" + boletaId + "/estado")
                        .header("Authorization", "Bearer " + cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ENTREGADO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCambiaEstadoDeBoleta() throws Exception {
        Long boletaId = crearBoleta(token("cliente@duoc.cl", "client1"));
        String admin = token("admin@duoc.cl", "admin123");

        mockMvc.perform(patch("/api/v1/boletas/" + boletaId + "/estado")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_TRANSITO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_TRANSITO"));
    }

    private Long crearBoleta(String token) throws Exception {
        String body = mockMvc.perform(post("/api/v1/boletas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":3,\"cantidad\":1}]}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    private int stockProducto(long id) throws Exception {
        String body = mockMvc.perform(get("/api/v1/productos/" + id))
                .andReturn().getResponse().getContentAsString();
        Number stock = JsonPath.read(body, "$.stock");
        return stock.intValue();
    }

    private String token(String correo, String clave) throws Exception {
        String body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"clave\":\"" + clave + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
