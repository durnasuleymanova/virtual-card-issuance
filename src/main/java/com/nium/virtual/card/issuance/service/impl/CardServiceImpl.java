package com.nium.virtual.card.issuance.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import com.nium.virtual.card.issuance.logging.LogExecution;
import com.nium.virtual.card.issuance.mapper.CardMapper;
import com.nium.virtual.card.issuance.model.enums.CardStatus;
import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.persistence.entity.Card;
import com.nium.virtual.card.issuance.persistence.repository.CardRepository;
import com.nium.virtual.card.issuance.service.CardService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CardServiceImpl implements CardService {
    private final CardRepository cardRepository;
    private final CardMapper mapper = CardMapper.INSTANCE;

    public CardServiceImpl(
        CardRepository cardRepository
    ) {
        this.cardRepository = cardRepository;
    }

    @LogExecution("createCard")
    @Transactional
    @Override
    public CardDetail createCard(CreateCardRequest request) {
        if (request.initialBalance() == null || request.initialBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance must be >= 0");
        }
        Card card = mapper.toCardEntity(request);
        card.setExpireAt(LocalDateTime.now().plusYears(1)); //assume that card will expire after a year

        card = cardRepository.save(card);

        return mapper.toCardDetail(card);
    }

    @LogExecution("getCard")
    @Override
    public CardDetail getCard(Long id) {
        return mapper.toCardDetail(cardRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Card not found")));
    }

    @LogExecution("updateBalance")
    @Override
    public void updateCardBalance(
        Card card,
        BigDecimal newAmount
    ) {
        card.setBalance(newAmount);
        cardRepository.save(card);
    }

    @LogExecution("updateCardStatus")
    @Override
    public void updateCardStatus() {
        List<Card> expiredCards = cardRepository.findAllByExpireAtBeforeAndStatus(LocalDate.now().atStartOfDay(), CardStatus.ACTIVE);
        expiredCards.forEach(card -> card.setStatus(CardStatus.CLOSED));
        cardRepository.saveAll(expiredCards);
    }
}
