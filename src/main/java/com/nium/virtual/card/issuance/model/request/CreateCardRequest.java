package com.nium.virtual.card.issuance.model.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCardRequest(
    @NotBlank(message = "cardholderName should not be empty") String cardholderName,
    @NotNull @Min(0) BigDecimal initialBalance
) {
}
