package com.vr.miniautorizador.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Dados para autorização de transação")
public record TransactionRequest(
        @Schema(description = "Chave de idempotência (UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
        String idempotencyKey,

        @Schema(description = "Número do cartão (16 dígitos)", example = "6549873025634501")
        String numeroCartao,

        @Schema(description = "Senha do cartão", example = "1234")
        String senhaCartao,

        @Schema(description = "Valor da transação", example = "10.00")
        BigDecimal valor
) {}
