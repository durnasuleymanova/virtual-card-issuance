package com.nium.virtual.card.issuance.controller;

import java.util.List;

import com.nium.virtual.card.issuance.model.request.AmountRequest;
import com.nium.virtual.card.issuance.model.response.TransactionDetail;
import com.nium.virtual.card.issuance.service.TransactionService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards/{cardId}")
@OpenAPIDefinition(info = @Info(title = "Transaction API"))
@SecurityScheme(name = "api-key", type = SecuritySchemeType.APIKEY, in = SecuritySchemeIn.HEADER)
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/topup")
    @RateLimiter(name = "topUp")
    @Operation(security = {@SecurityRequirement(name = "api-key")})
    public ResponseEntity<TransactionDetail> topUp(
        @PathVariable Long cardId,
        @Valid @RequestBody AmountRequest request
    ) {
        return ResponseEntity.ok(service.topUp(cardId, request));
    }

    @PostMapping("/spend")
    @RateLimiter(name = "spend")
    @Operation(security = {@SecurityRequirement(name = "api-key")})
    public ResponseEntity<TransactionDetail> spend(
        @PathVariable Long cardId,
        @Valid @RequestBody AmountRequest request
    ) {
        return ResponseEntity.ok(service.spend(cardId, request));
    }

    @GetMapping("/transactions")
    @RateLimiter(name = "getHistory")
    @Operation(security = {@SecurityRequirement(name = "api-key")})
    public ResponseEntity<List<TransactionDetail>> getHistory(@PathVariable Long cardId) {
        return ResponseEntity.ok(service.getHistory(cardId));
    }
}
