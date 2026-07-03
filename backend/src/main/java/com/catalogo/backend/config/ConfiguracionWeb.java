package com.catalogo.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * Habilita CORS (util para un cliente web) y define la metadata de OpenAPI.
 * Los clientes Android no requieren CORS, pero no molesta tenerlo abierto en dev.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Catalogo de Peliculas API",
        version = "1.0",
        description = "Backend Spring Boot + Oracle que sirve a los clientes Android (XML y Compose)."))
public class ConfiguracionWeb implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }
}
