package com.erick.pet_walking_api.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// Datos generales de la API + esquema "bearerAuth" para que Swagger UI muestre
// el botón "Authorize" y mande "Authorization: Bearer <jwt>" en cada request.
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Pet Walking API",
                version = "v1",
                description = "API de paseo y cuidado de mascotas: usuarios, paseadores, mascotas y citas."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Pega el token que devuelve POST /api/auth/login (sin el prefijo 'Bearer').")
public class OpenApiConfig {
}
