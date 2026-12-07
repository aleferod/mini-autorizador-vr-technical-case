package com.vr.miniautorizador.application.usecase;

import com.vr.miniautorizador.application.port.CardRepositoryPort;
import com.vr.miniautorizador.domain.card.Card;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateCardUseCase {

    private final CardRepositoryPort cardRepository;

    public CreateCardUseCase(CardRepositoryPort cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Transactional
    public CreationResult execute(String cardNumber, String password) {
        return cardRepository.findByNumber(cardNumber)
                .map(existingCard -> new CreationResult(false, existingCard))
                .orElseGet(() -> {
                    Card newCard = Card.create(cardNumber, password);
                    Card savedCard = cardRepository.save(newCard);
                    return new CreationResult(true, savedCard);
                });
    }

    public record CreationResult(boolean created, Card card) {}
}
