package com.vr.miniautorizador.integration;

import com.vr.miniautorizador.presentation.dto.CardRequest;
import com.vr.miniautorizador.presentation.dto.TransactionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String CARD_NUMBER = "6549873025634501";
    private static final String PASSWORD = "1234";

    @BeforeEach
    void setUp() throws Exception {
        CardRequest cardRequest = new CardRequest(CARD_NUMBER, PASSWORD);
        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardRequest)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Should authorize transaction successfully and return OK")
    void shouldAuthorizeTransactionSuccessfully() throws Exception {
        TransactionRequest request = new TransactionRequest(
                UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, new BigDecimal("10.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("OK"));

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("490.00"));
    }

    @Test
    @DisplayName("Should process multiple transactions until insufficient balance")
    void shouldProcessMultipleTransactionsUntilInsufficientBalance() throws Exception {
        BigDecimal transactionAmount = new BigDecimal("100.00");

        for (int i = 0; i < 5; i++) {
            TransactionRequest request = new TransactionRequest(
                    UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, transactionAmount);
            mockMvc.perform(post("/transacoes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(content().string("OK"));
        }

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("0.00"));

        TransactionRequest request = new TransactionRequest(
                UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, transactionAmount);
        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SALDO_INSUFICIENTE"));
    }

    @Test
    @DisplayName("Should return SENHA_INVALIDA for transaction with incorrect password")
    void shouldReturnInvalidPasswordForIncorrectPassword() throws Exception {
        TransactionRequest request = new TransactionRequest(
                UUID.randomUUID().toString(), CARD_NUMBER, "0000", new BigDecimal("10.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SENHA_INVALIDA"));
    }

    @Test
    @DisplayName("Should return CARTAO_INEXISTENTE for transaction with non-existent card")
    void shouldReturnNonExistentCardForUnregisteredCard() throws Exception {
        TransactionRequest request = new TransactionRequest(
                UUID.randomUUID().toString(), "0000000000000000", PASSWORD, new BigDecimal("10.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("CARTAO_INEXISTENTE"));
    }

    @Test
    @DisplayName("Should return SALDO_INSUFICIENTE when transaction amount exceeds balance")
    void shouldReturnInsufficientBalanceWhenAmountExceedsBalance() throws Exception {
        TransactionRequest request = new TransactionRequest(
                UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, new BigDecimal("600.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SALDO_INSUFICIENTE"));
    }

    @Test
    @DisplayName("Should be idempotent - return same result without debiting twice")
    void shouldBeIdempotentAndReturnSameResultWithoutDebitingTwice() throws Exception {
        String idempotencyKey = UUID.randomUUID().toString();
        TransactionRequest request = new TransactionRequest(
                idempotencyKey, CARD_NUMBER, PASSWORD, new BigDecimal("100.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("OK"));

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("400.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("OK"));

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("400.00"));
    }

    @Test
    @DisplayName("Should be idempotent for failed transactions too")
    void shouldBeIdempotentForFailedTransactionsToo() throws Exception {
        String idempotencyKey = UUID.randomUUID().toString();
        TransactionRequest request = new TransactionRequest(
                idempotencyKey, CARD_NUMBER, "0000", new BigDecimal("100.00"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SENHA_INVALIDA"));

        mockMvc.perform(post("/transacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string("SENHA_INVALIDA"));

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("500.00"));
    }
}
