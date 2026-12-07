package com.vr.miniautorizador.domain.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private final String idempotencyKey;
    private final String cardNumber;
    private final BigDecimal amount;
    private final TransactionResult result;
    private final LocalDateTime processedAt;

    private Transaction(String idempotencyKey, String cardNumber, BigDecimal amount,
                        TransactionResult result, LocalDateTime processedAt) {
        this.idempotencyKey = idempotencyKey;
        this.cardNumber = cardNumber;
        this.amount = amount;
        this.result = result;
        this.processedAt = processedAt;
    }

    public static Transaction create(String idempotencyKey, String cardNumber,
                                     BigDecimal amount, TransactionResult result) {
        return new Transaction(idempotencyKey, cardNumber, amount, result, LocalDateTime.now());
    }

    public static Transaction reconstitute(String idempotencyKey, String cardNumber,
                                           BigDecimal amount, TransactionResult result,
                                           LocalDateTime processedAt) {
        return new Transaction(idempotencyKey, cardNumber, amount, result, processedAt);
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionResult getResult() {
        return result;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
}
