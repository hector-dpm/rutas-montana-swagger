package com.tutorial.rutas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 *
 * <p>IMPORTANTE (alumnos):
 * <ul>
 *   <li>{@code @SpringBootApplication} = {@code @Configuration} + {@code @EnableAutoConfiguration}
 *       + {@code @ComponentScan}.</li>
 *   <li>El {@code @ComponentScan} busca @RestController, @Component, @Service... SOLO en este
 *       paquete ({@code com.tutorial.rutas}) y en sus subpaquetes. Si una clase está fuera,
 *       Spring no la ve y obtendremos errores del tipo "No qualifying bean".</li>
 *   <li>No hay que instalar Tomcat: Spring Boot lo trae embebido y arranca con este main().</li>
 * </ul>
 */
@SpringBootApplication
public class RutasApplication {

    public static void main(String[] args) {
        SpringApplication.run(RutasApplication.class, args);
    }
}
