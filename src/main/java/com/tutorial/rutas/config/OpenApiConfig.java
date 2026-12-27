package com.tutorial.rutas.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

/**
 * Configuración general de la documentación Swagger / OpenAPI (NUEVO).
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li><b>OpenAPI</b> es un ESTÁNDAR para describir APIs REST (qué URLs hay, qué reciben y qué
 *       devuelven). <b>Swagger UI</b> es la página web que muestra esa descripción y permite
 *       probar la API. <b>springdoc</b> es la librería que genera la descripción leyendo
 *       nuestro código.</li>
 *   <li>Esta clase es OPCIONAL: sin ella Swagger funcionaría igual, pero con un título genérico
 *       ("OpenAPI definition"). Aquí solo personalizamos la información de la cabecera.</li>
 *   <li>{@code @Configuration} + {@code @Bean}: Spring ejecuta este método al arrancar y
 *       guarda el objeto OpenAPI que devuelve. springdoc lo detecta y lo usa como base de la
 *       documentación.</li>
 *   <li>Está en el paquete {@code com.tutorial.rutas.config}, subpaquete de
 *       {@code com.tutorial.rutas}, así que el @ComponentScan lo encuentra.</li>
 * </ul>
 *
 * <p>DIRECCIONES (con la aplicación arrancada):
 * <pre>
 *   Swagger UI (probar la API):   http://localhost:8081/swagger-ui.html
 *   Documentación JSON (OpenAPI): http://localhost:8081/v3/api-docs
 *   Documentación YAML:           http://localhost:8081/v3/api-docs.yaml
 * </pre>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rutasOpenAPI() {
        return new OpenAPI()
                // Cabecera que aparece arriba en Swagger UI.
                .info(new Info()
                        .title("API de Rutas de Montaña de España")
                        .version("1.0.0")
                        .description("API REST didáctica para gestionar rutas de montaña. "
                                + "Los datos se guardan en una base de datos MySQL y las operaciones "
                                + "disponibles son listar, consultar, crear, modificar y borrar. "
                                + "Los datos de ejemplo son aproximados y con fines didácticos."))
                // Servidor al que Swagger UI enviará las peticiones al pulsar "Execute".
                .servers(List.of(new Server()
                        .url("http://localhost:8081")
                        .description("Servidor local de desarrollo")));
    }
}
