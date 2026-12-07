package com.vr.miniautorizador.application.port;

import com.vr.miniautorizador.domain.transaction.Transaction;

import java.util.Optional;

public interface TransactionRepositoryPort {

    Transaction save(Transaction transaction);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}
