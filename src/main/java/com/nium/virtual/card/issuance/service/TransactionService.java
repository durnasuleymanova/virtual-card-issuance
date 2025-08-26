package com.nium.virtual.card.issuance.service;

import java.util.List;

import com.nium.virtual.card.issuance.model.request.AmountRequest;
import com.nium.virtual.card.issuance.model.response.TransactionDetail;

public interface TransactionService {
    TransactionDetail topUp(
        Long  cardId,
        AmountRequest request
    );

    TransactionDetail spend(
        Long  cardId,
        AmountRequest request
    );

    List<TransactionDetail> getHistory(
        Long  cardId
    );
}
