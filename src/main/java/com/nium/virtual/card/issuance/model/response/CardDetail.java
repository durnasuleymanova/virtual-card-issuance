package com.nium.virtual.card.issuance.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.nium.virtual.card.issuance.model.enums.CardStatus;

public record CardDetail(Long id,
                         String cardholderName,
                         BigDecimal balance,
                         CardStatus status,
                         LocalDateTime createdAt) {
}