package com.vr.miniautorizador.presentation.dto;

import com.vr.miniautorizador.domain.card.Card;

public record CardResponse(
        String senha,
        String numeroCartao
) {

    public static CardResponse fromDomain(Card card) {
        return new CardResponse(card.getPassword(), card.getCardNumber());
    }
}
