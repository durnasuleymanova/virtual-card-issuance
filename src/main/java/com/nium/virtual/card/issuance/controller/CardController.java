package com.nium.virtual.card.issuance.controller;

import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.service.CardService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
@OpenAPIDefinition(info = @Info(title = "Card API"))
@SecurityScheme(name = "api-key", type = SecuritySchemeType.APIKEY, in = SecuritySchemeIn.HEADER)
public class CardController {

    private final CardService service;

    public CardController(CardService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Timed(value = "cards.create", histogram = true)
    @RateLimiter(name = "createCardController")
    @Operation(security = {@SecurityRequirement(name = "api-key")})
    public ResponseEntity<CardDetail> create(@Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCard(request));
    }

    @GetMapping("/{id}")
    @Timed(value = "cards.get", histogram = true)
    @RateLimiter(name = "getCardController")
    @Operation(security = {@SecurityRequirement(name = "api-key")})
    public ResponseEntity<CardDetail> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getCard(id));
    }
}
