package com.vr.miniautorizador.application.usecase;

import com.vr.miniautorizador.application.port.CardRepositoryPort;
import com.vr.miniautorizador.domain.card.Card;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class GetBalanceUseCase {

    private final CardRepositoryPort cardRepository;

    public GetBalanceUseCase(CardRepositoryPort cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Transactional(readOnly = true)
    public Optional<BigDecimal> execute(String cardNumber) {
        return cardRepository.findByNumber(cardNumber)
                .map(Card::getBalance);
    }
}
