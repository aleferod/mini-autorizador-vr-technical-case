package com.vr.miniautorizador.infrastructure.persistence.adapter;

import com.vr.miniautorizador.application.port.CardRepositoryPort;
import com.vr.miniautorizador.domain.card.Card;
import com.vr.miniautorizador.infrastructure.persistence.entity.CardEntity;
import com.vr.miniautorizador.infrastructure.persistence.repository.CardJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CardRepositoryAdapter implements CardRepositoryPort {

    private final CardJpaRepository jpaRepository;

    public CardRepositoryAdapter(CardJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Card save(Card card) {
        CardEntity entity = CardEntity.fromDomain(card);
        CardEntity savedEntity = jpaRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Card> findByNumber(String cardNumber) {
        return jpaRepository.findById(cardNumber)
                .map(CardEntity::toDomain);
    }

    @Override
    public Optional<Card> findByNumberWithLock(String cardNumber) {
        return jpaRepository.findByCardNumberWithLock(cardNumber)
                .map(CardEntity::toDomain);
    }
}
