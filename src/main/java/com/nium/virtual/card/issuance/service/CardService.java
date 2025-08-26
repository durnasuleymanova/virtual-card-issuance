package com.nium.virtual.card.issuance.service;

import java.math.BigDecimal;

import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.persistence.entity.Card;

public interface CardService {

    CardDetail createCard(CreateCardRequest request);

    CardDetail getCard(Long id);

    void updateCardStatus();

    void updateCardBalance(
        Card card,
        BigDecimal newAmount
    );
}
