package com.nium.virtual.card.issuance.controller;

import com.nium.virtual.card.issuance.model.enums.TransactionStatus;
import com.nium.virtual.card.issuance.model.request.AmountRequest;
import com.nium.virtual.card.issuance.model.response.TransactionDetail;
import com.nium.virtual.card.issuance.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TransactionService transactionService;

    private static final String API_KEY = "my-secret-key-12345";

    @Test
    void topUp_returnsTransaction() throws Exception {
        var tx = new TransactionDetail(1L, 1L, "TOPUP", BigDecimal.valueOf(50), BigDecimal.valueOf(50), TransactionStatus.SUCCESSFUL, LocalDateTime.now());
        Mockito.when(transactionService.topUp(eq(1L), any(AmountRequest.class))).thenReturn(tx);

        mvc.perform(post("/api/v1/cards/1/topup")
                        .header("api-key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":50}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.type").value("TOPUP"))
           .andExpect(jsonPath("$.amount").value(50));
    }

    @Test
    void spend_returnsTransaction() throws Exception {
        var tx = new TransactionDetail(2L, 1L, "SPEND", BigDecimal.valueOf(20), BigDecimal.valueOf(50), TransactionStatus.SUCCESSFUL, LocalDateTime.now());
        Mockito.when(transactionService.spend(eq(1L), any(AmountRequest.class))).thenReturn(tx);

        mvc.perform(post("/api/v1/cards/1/spend")
                        .header("api-key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":20}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.type").value("SPEND"))
           .andExpect(jsonPath("$.amount").value(20));
    }

    @Test
    void getHistory_returnsList() throws Exception {
        var tx1 = new TransactionDetail(1L, 1L, "TOPUP", BigDecimal.valueOf(100), BigDecimal.valueOf(100), TransactionStatus.SUCCESSFUL, LocalDateTime.now());
        var tx2 = new TransactionDetail(2L, 1L, "SPEND", BigDecimal.valueOf(30), BigDecimal.valueOf(50), TransactionStatus.SUCCESSFUL, LocalDateTime.now());
        Mockito.when(transactionService.getHistory(1L)).thenReturn(List.of(tx1, tx2));

        mvc.perform(get("/api/v1/cards/1/transactions")
                        .header("api-key", API_KEY))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[0].type").value("TOPUP"))
           .andExpect(jsonPath("$[1].type").value("SPEND"));
    }
}
