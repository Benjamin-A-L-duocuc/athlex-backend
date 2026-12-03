package com.athlex.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class StartupLinksLogger {

    @Value("${server.port:4040}")
    private int puerto;

    @Value("${server.servlet.context-path:}")
    private String rutaContexto;

    @Value("${springdoc.swagger-ui.path:/swagger-ui.html}")
    private String rutaSwagger;

    @EventListener(ApplicationReadyEvent.class)
    public void mostrarEnlaces() {
        String base = "http://localhost:" + puerto + rutaContexto;

        log.info("""

                ============================================================
                 Athlex Store API disponible
                ------------------------------------------------------------
                 API:          {}/api/v1
                 Swagger UI:   {}{}
                 OpenAPI JSON: {}/v3/api-docs
                 Frontend:     http://localhost:3000 (si está iniciado)
                ============================================================
                """, base, base, rutaSwagger, base);
    }
}
