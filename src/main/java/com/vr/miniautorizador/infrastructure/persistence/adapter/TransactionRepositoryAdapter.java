package com.vr.miniautorizador.infrastructure.persistence.adapter;

import com.vr.miniautorizador.application.port.TransactionRepositoryPort;
import com.vr.miniautorizador.domain.transaction.Transaction;
import com.vr.miniautorizador.infrastructure.persistence.entity.TransactionEntity;
import com.vr.miniautorizador.infrastructure.persistence.repository.TransactionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TransactionRepositoryAdapter implements TransactionRepositoryPort {

    private final TransactionJpaRepository jpaRepository;

    public TransactionRepositoryAdapter(TransactionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = TransactionEntity.fromDomain(transaction);
        TransactionEntity savedEntity = jpaRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Transaction> findByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.findById(idempotencyKey)
                .map(TransactionEntity::toDomain);
    }
}
