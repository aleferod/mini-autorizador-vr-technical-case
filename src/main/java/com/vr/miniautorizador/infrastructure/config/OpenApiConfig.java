package com.vr.miniautorizador.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mini Autorizador VR API")
                        .version("1.0.0")
                        .description("""
                                API para autorização de transações com cartões VR Benefícios.

                                ## Funcionalidades
                                - Criação de cartões com saldo inicial de R$ 500,00
                                - Consulta de saldo
                                - Autorização de transações com validações de:
                                  - Existência do cartão
                                  - Senha válida
                                  - Saldo suficiente

                                ## Concorrência
                                A API utiliza lock pessimista para garantir consistência em transações concorrentes.

                                ## Idempotência
                                As transações são idempotentes através do campo `idempotencyKey`.
                                """)
                        .contact(new Contact()
                                .name("VR Benefícios")
                                .email("contato@vr.com.br")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development")
                ));
    }
}
