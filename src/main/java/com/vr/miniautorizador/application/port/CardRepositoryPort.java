package com.vr.miniautorizador.application.port;

import com.vr.miniautorizador.domain.card.Card;

import java.util.Optional;

public interface CardRepositoryPort {

    Card save(Card card);

    Optional<Card> findByNumber(String cardNumber);

    Optional<Card> findByNumberWithLock(String cardNumber);
}
