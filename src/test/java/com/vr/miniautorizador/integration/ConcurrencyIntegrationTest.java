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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ConcurrencyIntegrationTest {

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
    @DisplayName("Should ensure consistency in concurrent transactions - only one should be approved when balance is insufficient for both")
    void shouldEnsureConsistencyInConcurrentTransactions() throws Exception {
        int threadCount = 2;
        BigDecimal transactionAmount = new BigDecimal("300.00");

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger approvedTransactions = new AtomicInteger(0);
        AtomicInteger rejectedTransactions = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    TransactionRequest request = new TransactionRequest(
                            UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, transactionAmount);

                    mockMvc.perform(post("/transacoes")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                int statusCode = result.getResponse().getStatus();
                                String body = result.getResponse().getContentAsString();

                                if (statusCode == 201 && "OK".equals(body)) {
                                    approvedTransactions.incrementAndGet();
                                } else if (statusCode == 422 && "SALDO_INSUFICIENTE".equals(body)) {
                                    rejectedTransactions.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        latch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        assertEquals(1, approvedTransactions.get(), "Only one transaction should have been approved");
        assertEquals(1, rejectedTransactions.get(), "One transaction should have been rejected due to insufficient balance");

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String balance = result.getResponse().getContentAsString();
                    assertEquals("200.00", balance, "Final balance should be 200.00 (500.00 - 300.00)");
                });
    }

    @Test
    @DisplayName("Should process multiple concurrent transactions correctly")
    void shouldProcessMultipleConcurrentTransactionsCorrectly() throws Exception {
        int threadCount = 10;
        BigDecimal transactionAmount = new BigDecimal("50.00");

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger approvedTransactions = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    TransactionRequest request = new TransactionRequest(
                            UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, transactionAmount);

                    mockMvc.perform(post("/transacoes")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                if (result.getResponse().getStatus() == 201) {
                                    approvedTransactions.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        latch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        assertEquals(10, approvedTransactions.get(), "All 10 transactions should have been approved");

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String balance = result.getResponse().getContentAsString();
                    assertEquals("0.00", balance, "Final balance should be 0.00");
                });
    }

    @Test
    @DisplayName("Should ensure idempotency with same key from multiple threads - only one debit should occur")
    void shouldEnsureIdempotencyWithSameKeyFromMultipleThreads() throws Exception {
        int threadCount = 10;
        BigDecimal transactionAmount = new BigDecimal("100.00");
        String sharedIdempotencyKey = UUID.randomUUID().toString();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successResponses = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    TransactionRequest request = new TransactionRequest(
                            sharedIdempotencyKey, CARD_NUMBER, PASSWORD, transactionAmount);

                    mockMvc.perform(post("/transacoes")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                int statusCode = result.getResponse().getStatus();
                                String body = result.getResponse().getContentAsString();

                                if (statusCode == 201 && "OK".equals(body)) {
                                    successResponses.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        latch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        assertEquals(10, successResponses.get(),
                "All 10 requests should return OK (idempotent response)");

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String balance = result.getResponse().getContentAsString();
                    assertEquals("400.00", balance,
                            "Balance should be 400.00 (only one debit of 100.00 should occur)");
                });
    }

    @Test
    @DisplayName("Should handle high-load concurrent transactions maintaining consistency")
    void shouldHandleHighLoadConcurrentTransactionsMaintainingConsistency() throws Exception {
        int threadCount = 20;
        BigDecimal transactionAmount = new BigDecimal("25.00");

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger approvedTransactions = new AtomicInteger(0);
        AtomicInteger rejectedTransactions = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    TransactionRequest request = new TransactionRequest(
                            UUID.randomUUID().toString(), CARD_NUMBER, PASSWORD, transactionAmount);

                    mockMvc.perform(post("/transacoes")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                int statusCode = result.getResponse().getStatus();
                                String body = result.getResponse().getContentAsString();

                                if (statusCode == 201 && "OK".equals(body)) {
                                    approvedTransactions.incrementAndGet();
                                } else if (statusCode == 422 && "SALDO_INSUFICIENTE".equals(body)) {
                                    rejectedTransactions.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        latch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        assertEquals(20, approvedTransactions.get(),
                "All 20 transactions of 25.00 should be approved (total 500.00)");
        assertEquals(0, rejectedTransactions.get(),
                "No transactions should be rejected");

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String balance = result.getResponse().getContentAsString();
                    assertEquals("0.00", balance, "Final balance should be 0.00");
                });
    }

    @Test
    @DisplayName("Should prevent double debit with race condition on same idempotency key")
    void shouldPreventDoubleDebitWithRaceConditionOnSameIdempotencyKey() throws Exception {
        int threadCount = 5;
        BigDecimal transactionAmount = new BigDecimal("500.00");
        String sharedIdempotencyKey = UUID.randomUUID().toString();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger okResponses = new AtomicInteger(0);
        AtomicInteger insufficientBalanceResponses = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    latch.await();
                    TransactionRequest request = new TransactionRequest(
                            sharedIdempotencyKey, CARD_NUMBER, PASSWORD, transactionAmount);

                    mockMvc.perform(post("/transacoes")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request)))
                            .andDo(result -> {
                                int statusCode = result.getResponse().getStatus();
                                String body = result.getResponse().getContentAsString();

                                if (statusCode == 201 && "OK".equals(body)) {
                                    okResponses.incrementAndGet();
                                } else if (statusCode == 422 && "SALDO_INSUFICIENTE".equals(body)) {
                                    insufficientBalanceResponses.incrementAndGet();
                                }
                            });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }

        latch.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        assertEquals(5, okResponses.get(),
                "All 5 requests with same idempotency key should return OK");
        assertEquals(0, insufficientBalanceResponses.get(),
                "No SALDO_INSUFICIENTE should occur - idempotency prevents re-processing");

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String balance = result.getResponse().getContentAsString();
                    assertEquals("0.00", balance,
                            "Balance should be 0.00 (single debit of 500.00)");
                });
    }
}
