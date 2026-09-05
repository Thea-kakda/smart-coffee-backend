package com.smartcoffee.config;
import io.swagger.v3.oas.models.OpenAPI; import io.swagger.v3.oas.models.info.Info; import org.springframework.context.annotation.*;
@Configuration public class OpenApiConfig { @Bean OpenAPI openApi(){return new OpenAPI().info(new Info().title("SMART Coffee & Bakery API").version("v1"));} }
