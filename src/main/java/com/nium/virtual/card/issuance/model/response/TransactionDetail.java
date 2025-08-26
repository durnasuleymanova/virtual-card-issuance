package com.nium.virtual.card.issuance.model.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.nium.virtual.card.issuance.model.enums.TransactionStatus;

public record TransactionDetail(
    Long id,
    Long cardId,
    String type,
    BigDecimal amount,
    BigDecimal balance,
    TransactionStatus status,
    LocalDateTime createdAt
) {
}
