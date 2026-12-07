package com.vr.miniautorizador.presentation.dto;

import com.vr.miniautorizador.domain.card.Card;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados do cartão criado")
public record CardResponse(
        @Schema(description = "Senha do cartão", example = "1234")
        String senha,

        @Schema(description = "Número do cartão", example = "6549873025634501")
        String numeroCartao
) {

    public static CardResponse fromDomain(Card card) {
        return new CardResponse(card.getPassword(), card.getCardNumber());
    }
}
