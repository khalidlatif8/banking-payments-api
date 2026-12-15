package com.khalidlatif.banking.config;
import io.swagger.v3.oas.models.*;import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;
@Configuration public class OpenApiConfig {
 @Bean OpenAPI openAPI(){return new OpenAPI().info(new Info().title("Banking Payments API").version("1.0.0")
  .description("Portfolio demo: accounts, deposits, withdrawals, idempotent transfers and a double-entry ledger. Send X-API-Key: demo-api-key locally."))
  .addSecurityItem(new SecurityRequirement().addList("apiKey"))
  .components(new Components().addSecuritySchemes("apiKey",new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name("X-API-Key")));}
}
