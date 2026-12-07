package com.vr.miniautorizador.presentation.dto;

import java.math.BigDecimal;

public record TransactionRequest(
        String idempotencyKey,
        String numeroCartao,
        String senhaCartao,
        BigDecimal valor
) {}
