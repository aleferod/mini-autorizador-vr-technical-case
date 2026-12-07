package com.vr.miniautorizador.application.usecase;

import com.vr.miniautorizador.application.port.CardRepositoryPort;
import com.vr.miniautorizador.application.port.TransactionRepositoryPort;
import com.vr.miniautorizador.domain.card.Card;
import com.vr.miniautorizador.domain.transaction.Transaction;
import com.vr.miniautorizador.domain.transaction.TransactionResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AuthorizeTransactionUseCase {

    private final CardRepositoryPort cardRepository;
    private final TransactionRepositoryPort transactionRepository;

    public AuthorizeTransactionUseCase(CardRepositoryPort cardRepository,
                                       TransactionRepositoryPort transactionRepository) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResult execute(String idempotencyKey, String cardNumber,
                                     String password, BigDecimal amount) {
        Optional<Card> cardOpt = cardRepository.findByNumberWithLock(cardNumber);

        return cardOpt
                .map(card -> processWithIdempotency(idempotencyKey, card, password, amount))
                .orElseGet(() -> handleNonExistentCard(idempotencyKey, cardNumber, amount));
    }

    private TransactionResult processWithIdempotency(String idempotencyKey, Card card,
                                                     String password, BigDecimal amount) {
        return transactionRepository.findByIdempotencyKey(idempotencyKey)
                .map(Transaction::getResult)
                .orElseGet(() -> processNewTransaction(idempotencyKey, card, password, amount));
    }

    private TransactionResult processNewTransaction(String idempotencyKey, Card card,
                                                    String password, BigDecimal amount) {
        TransactionResult result = validateAndProcessTransaction(card, password, amount);

        Transaction transaction = Transaction.create(idempotencyKey, card.getCardNumber(), amount, result);
        transactionRepository.save(transaction);

        return result;
    }

    private TransactionResult handleNonExistentCard(String idempotencyKey, String cardNumber, BigDecimal amount) {
        return transactionRepository.findByIdempotencyKey(idempotencyKey)
                .map(Transaction::getResult)
                .orElseGet(() -> {
                    Transaction transaction = Transaction.create(
                            idempotencyKey, cardNumber, amount, TransactionResult.CARTAO_INEXISTENTE);
                    transactionRepository.save(transaction);
                    return TransactionResult.CARTAO_INEXISTENTE;
                });
    }

    private TransactionResult validateAndProcessTransaction(Card card, String password, BigDecimal amount) {
        return validatePassword(card, password)
                .or(() -> validateBalance(card, amount))
                .orElseGet(() -> processTransaction(card, amount));
    }

    private Optional<TransactionResult> validatePassword(Card card, String password) {
        return card.isPasswordValid(password)
                ? Optional.empty()
                : Optional.of(TransactionResult.SENHA_INVALIDA);
    }

    private Optional<TransactionResult> validateBalance(Card card, BigDecimal amount) {
        return card.hasSufficientBalance(amount)
                ? Optional.empty()
                : Optional.of(TransactionResult.SALDO_INSUFICIENTE);
    }

    private TransactionResult processTransaction(Card card, BigDecimal amount) {
        card.debit(amount);
        cardRepository.save(card);
        return TransactionResult.OK;
    }
}
