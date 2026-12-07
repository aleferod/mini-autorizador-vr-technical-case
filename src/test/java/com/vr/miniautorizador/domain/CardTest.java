package com.vr.miniautorizador.domain;

import com.vr.miniautorizador.domain.card.Card;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardTest {

    @Test
    @DisplayName("Should create card with initial balance of 500.00")
    void shouldCreateCardWithInitialBalance() {
        Card card = Card.create("1234567890123456", "1234");

        assertEquals("1234567890123456", card.getCardNumber());
        assertEquals("1234", card.getPassword());
        assertEquals(new BigDecimal("500.00"), card.getBalance());
    }

    @Test
    @DisplayName("Should validate password correctly")
    void shouldValidatePasswordCorrectly() {
        Card card = Card.create("1234567890123456", "1234");

        assertTrue(card.isPasswordValid("1234"));
        assertFalse(card.isPasswordValid("0000"));
        assertFalse(card.isPasswordValid(""));
        assertFalse(card.isPasswordValid("12345"));
    }

    @Test
    @DisplayName("Should verify sufficient balance correctly")
    void shouldVerifySufficientBalanceCorrectly() {
        Card card = Card.create("1234567890123456", "1234");

        assertTrue(card.hasSufficientBalance(new BigDecimal("500.00")));
        assertTrue(card.hasSufficientBalance(new BigDecimal("499.99")));
        assertTrue(card.hasSufficientBalance(new BigDecimal("0.01")));
        assertFalse(card.hasSufficientBalance(new BigDecimal("500.01")));
        assertFalse(card.hasSufficientBalance(new BigDecimal("1000.00")));
    }

    @Test
    @DisplayName("Should debit amount from balance correctly")
    void shouldDebitAmountFromBalanceCorrectly() {
        Card card = Card.create("1234567890123456", "1234");

        card.debit(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("400.00"), card.getBalance());

        card.debit(new BigDecimal("50.50"));
        assertEquals(new BigDecimal("349.50"), card.getBalance());
    }

    @Test
    @DisplayName("Should reconstitute card with specific values")
    void shouldReconstituteCardWithSpecificValues() {
        Card card = Card.reconstitute("1234567890123456", "5678", new BigDecimal("123.45"), 1L);

        assertEquals("1234567890123456", card.getCardNumber());
        assertEquals("5678", card.getPassword());
        assertEquals(new BigDecimal("123.45"), card.getBalance());
        assertEquals(1L, card.getVersion());
    }
}
