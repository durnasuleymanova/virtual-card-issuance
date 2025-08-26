package com.nium.virtual.card.issuance.model.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public record AmountRequest(@NotNull BigDecimal amount) {
}
