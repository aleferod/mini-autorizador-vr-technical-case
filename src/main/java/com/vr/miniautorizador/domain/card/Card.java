package com.vr.miniautorizador.domain.card;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class Card {

    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("500.00");

    private final String cardNumber;
    private final String password;
    private BigDecimal balance;
    private final Long version;

    private Card(String cardNumber, String password, BigDecimal balance, Long version) {
        this.cardNumber = cardNumber;
        this.password = password;
        this.balance = balance;
        this.version = version;
    }

    public static Card create(String cardNumber, String password) {
        return new Card(cardNumber, password, INITIAL_BALANCE, null);
    }

    public static Card reconstitute(String cardNumber, String password, BigDecimal balance, Long version) {
        return new Card(cardNumber, password, balance, version);
    }

    public boolean isPasswordValid(String password) {
        return this.password.equals(password);
    }

    public boolean hasSufficientBalance(BigDecimal amount) {
        return this.balance.compareTo(amount) >= 0;
    }

    public void debit(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

}
