package com.nium.virtual.card.issuance.controller;

import com.nium.virtual.card.issuance.model.enums.CardStatus;
import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.service.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    private Long cardId;
    private CardDetail cardDetail;
    private static final String API_KEY = "my-secret-key-12345";

    @BeforeEach
    void setUp() {
        cardId = 1213234214L;
        cardDetail = new CardDetail(
            cardId,
            "Test User",
            BigDecimal.valueOf(500),
            CardStatus.ACTIVE,
            LocalDateTime.of(2025, 1, 1, 10, 0)
        );
    }

    @Test
    void testCreateCard() throws Exception {
        Mockito.when(cardService.createCard(any(CreateCardRequest.class)))
               .thenReturn(cardDetail);

        String body = "{\"cardholderName\":\"Test User\", \"initialBalance\": 500}";

        mockMvc.perform(post("/api/v1/cards")
                            .header("api-key", API_KEY)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.id").value(cardId.toString()))
               .andExpect(jsonPath("$.cardholderName").value("Test User"))
               .andExpect(jsonPath("$.balance").value(500))
               .andExpect(jsonPath("$.status").value("ACTIVE"))
               .andExpect(jsonPath("$.createdAt").value("2025-01-01T10:00:00"));
    }

    @Test
    void testGetCard() throws Exception {
        Mockito.when(cardService.getCard(eq(cardId)))
               .thenReturn(cardDetail);

        mockMvc.perform(get("/api/v1/cards/{id}", cardId).header("api-key", API_KEY))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(cardId.toString()))
               .andExpect(jsonPath("$.cardholderName").value("Test User"))
               .andExpect(jsonPath("$.balance").value(500))
               .andExpect(jsonPath("$.status").value("ACTIVE"))
               .andExpect(jsonPath("$.createdAt").value("2025-01-01T10:00:00"));
    }
}
