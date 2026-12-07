package com.vr.miniautorizador.integration;

import com.vr.miniautorizador.presentation.dto.CardRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String CARD_NUMBER = "6549873025634501";
    private static final String PASSWORD = "1234";

    @Test
    @DisplayName("Should create a card successfully and return status 201")
    void shouldCreateCardSuccessfully() throws Exception {
        CardRequest request = new CardRequest(CARD_NUMBER, PASSWORD);

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCartao").value(CARD_NUMBER))
                .andExpect(jsonPath("$.senha").value(PASSWORD));
    }

    @Test
    @DisplayName("Should return status 422 when trying to create an existing card")
    void shouldReturn422WhenCardAlreadyExists() throws Exception {
        CardRequest request = new CardRequest(CARD_NUMBER, PASSWORD);

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.numeroCartao").value(CARD_NUMBER))
                .andExpect(jsonPath("$.senha").value(PASSWORD));
    }

    @Test
    @DisplayName("Should return initial balance of 500.00 for newly created card")
    void shouldReturnInitialBalanceForNewlyCreatedCard() throws Exception {
        CardRequest request = new CardRequest(CARD_NUMBER, PASSWORD);

        mockMvc.perform(post("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/cartoes/{numeroCartao}", CARD_NUMBER))
                .andExpect(status().isOk())
                .andExpect(content().string("500.00"));
    }

    @Test
    @DisplayName("Should return status 404 when querying balance of non-existent card")
    void shouldReturn404ForNonExistentCard() throws Exception {
        mockMvc.perform(get("/cartoes/{numeroCartao}", "0000000000000000"))
                .andExpect(status().isNotFound());
    }
}
