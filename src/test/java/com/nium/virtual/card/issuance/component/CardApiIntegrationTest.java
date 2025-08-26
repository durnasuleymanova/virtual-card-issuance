package com.nium.virtual.card.issuance.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

@AutoConfigureMockMvc
class CardApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    private static final String API_KEY = "my-secret-key-12345";

    @Test
    void createCard_topup_and_spend() throws Exception {
        // Create Card
        var create = mvc.perform(post("/api/v1/cards")
                                     .contentType(MediaType.APPLICATION_JSON)
                                     .header("api-key", API_KEY)
                                     .content("""
                                                    {"cardholderName":"Tester Testie","initialBalance":100}
                                                  """))
                        .andExpect(status().isCreated())
                        .andReturn();

        JsonNode card = om.readTree(create.getResponse().getContentAsString());
        Long cardId = card.get("id").longValue();
        assertThat(card.get("balance").decimalValue()).isEqualByComparingTo(BigDecimal.valueOf(100));

        // Topup
        var topup = mvc.perform(post("/api/v1/cards/" + cardId + "/topup")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .header("api-key", API_KEY)
                                    .content("{\"amount\":50}"))
                       .andExpect(status().isOk())
                       .andReturn();

        JsonNode tx = om.readTree(topup.getResponse().getContentAsString());
        assertThat(tx.get("status").asText()).isEqualTo("SUCCESSFUL");

        // Spend
        var spend = mvc.perform(post("/api/v1/cards/" + cardId + "/spend")
                                    .header("api-key", API_KEY)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"amount\":120}"))
                       .andExpect(status().isOk())
                       .andReturn();

        JsonNode spendTx = om.readTree(spend.getResponse().getContentAsString());
        assertThat(spendTx.get("status").asText()).isEqualTo("SUCCESSFUL");

        // Check final balance
        var getCard = mvc.perform(get("/api/v1/cards/" + cardId).header("api-key", API_KEY))
                         .andExpect(status().isOk())
                         .andReturn();

        JsonNode updatedCard = om.readTree(getCard.getResponse().getContentAsString());
        assertThat(updatedCard.get("balance").decimalValue()).isEqualByComparingTo(BigDecimal.valueOf(30));
    }
}
