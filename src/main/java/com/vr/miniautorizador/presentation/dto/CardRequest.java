package com.vr.miniautorizador.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para criação de um novo cartão")
public record CardRequest(
        @Schema(description = "Número do cartão (16 dígitos)", example = "6549873025634501")
        String numeroCartao,

        @Schema(description = "Senha do cartão", example = "1234")
        String senha
) {}
