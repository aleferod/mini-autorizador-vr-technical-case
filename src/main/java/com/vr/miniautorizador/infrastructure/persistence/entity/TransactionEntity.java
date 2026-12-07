package com.vr.miniautorizador.infrastructure.persistence.entity;

import com.vr.miniautorizador.domain.transaction.Transaction;
import com.vr.miniautorizador.domain.transaction.TransactionResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@Getter
@Entity
@Table(name = "transacoes")
public class TransactionEntity {

    @Id
    @Column(name = "idempotency_key", length = 64)
    private String idempotencyKey;

    @Column(name = "numero_cartao", nullable = false, length = 16)
    private String cardNumber;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado", nullable = false)
    private TransactionResult result;

    @Column(name = "processado_em", nullable = false)
    private LocalDateTime processedAt;

    public TransactionEntity(String idempotencyKey, String cardNumber, BigDecimal amount,
                             TransactionResult result, LocalDateTime processedAt) {
        this.idempotencyKey = idempotencyKey;
        this.cardNumber = cardNumber;
        this.amount = amount;
        this.result = result;
        this.processedAt = processedAt;
    }

    public static TransactionEntity fromDomain(Transaction transaction) {
        return new TransactionEntity(
                transaction.getIdempotencyKey(),
                transaction.getCardNumber(),
                transaction.getAmount(),
                transaction.getResult(),
                transaction.getProcessedAt()
        );
    }

    public Transaction toDomain() {
        return Transaction.reconstitute(idempotencyKey, cardNumber, amount, result, processedAt);
    }
}
