package com.nium.virtual.card.issuance.service.impl;

import com.nium.virtual.card.issuance.mapper.TransactionMapper;
import com.nium.virtual.card.issuance.model.enums.CardStatus;
import com.nium.virtual.card.issuance.model.enums.TransactionType;
import com.nium.virtual.card.issuance.model.request.AmountRequest;
import com.nium.virtual.card.issuance.model.response.TransactionDetail;
import com.nium.virtual.card.issuance.persistence.entity.Card;
import com.nium.virtual.card.issuance.persistence.entity.Transaction;
import com.nium.virtual.card.issuance.persistence.repository.CardRepository;
import com.nium.virtual.card.issuance.persistence.repository.TransactionRepository;
import com.nium.virtual.card.issuance.service.CardService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private CardService cardService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    private TransactionMapper mapper = TransactionMapper.INSTANCE;

    private TransactionServiceImpl transactionService;

    private Card activeCard;
    private Long cardId;

    @BeforeEach
    void setUp() {
        cardId = 1234567898765432L;

        activeCard = new Card();
        activeCard.setId(cardId);
        activeCard.setCardholderName("Test User");
        activeCard.setBalance(BigDecimal.valueOf(200));
        activeCard.setStatus(CardStatus.ACTIVE);
        activeCard.setCreatedAt(LocalDateTime.now());
        activeCard.setExpireAt(LocalDateTime.now().plusYears(1));

        transactionService = new TransactionServiceImpl(
            cardService,
            transactionRepository,
            new SimpleMeterRegistry(),
            cardRepository
        );
    }

    @Test
    void topUp_shouldIncreaseBalanceAndReturnTransactionDetail() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(activeCard));

        AmountRequest request = new AmountRequest(BigDecimal.valueOf(50));

        TransactionDetail result = transactionService.topUp(cardId, request);

        assertThat(result).isNotNull();
        assertThat(result.type()).isEqualTo(TransactionType.TOPUP.name());
        assertThat(result.amount()).isEqualByComparingTo("50");
        assertThat(result.status().name()).isEqualTo("SUCCESSFUL");

        verify(transactionRepository).save(any(Transaction.class));
        verify(cardService).updateCardBalance(activeCard, BigDecimal.valueOf(250));
    }

    @Test
    void spend_shouldDecreaseBalanceAndReturnTransactionDetail() {
        Transaction tx = new Transaction();
        tx.setCardId(cardId);
        tx.setType(TransactionType.SPEND);
        tx.setAmount(BigDecimal.valueOf(100));
        tx.setBalance(BigDecimal.valueOf(100));
        tx.markSuccess();
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(activeCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(tx);

        AmountRequest request = new AmountRequest(BigDecimal.valueOf(100));

        TransactionDetail result = transactionService.spend(cardId, request);

        assertThat(result.type()).isEqualTo(TransactionType.SPEND.name());
        assertThat(result.amount()).isEqualByComparingTo("100");
        assertThat(result.status().name()).isEqualTo("SUCCESSFUL");
        assertThat(result.balance()).isEqualByComparingTo("100");

        verify(transactionRepository).save(any(Transaction.class));
        verify(cardService).updateCardBalance(activeCard, BigDecimal.valueOf(100));
    }

    @Test
    void spend_shouldMarkDeclinedIfInsufficientBalance() {
        Transaction tx = new Transaction();
        tx.setCardId(cardId);
        tx.setType(TransactionType.SPEND);
        tx.setAmount(BigDecimal.valueOf(50));
        tx.setBalance(BigDecimal.valueOf(500));
        tx.markDeclined();
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(activeCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(tx);

        AmountRequest request = new AmountRequest(BigDecimal.valueOf(500));

        TransactionDetail result = transactionService.spend(cardId, request);

        assertThat(result.type()).isEqualTo(TransactionType.SPEND.name());
        assertThat(result.status().name()).isEqualTo("DECLINE");
        verify(transactionRepository).save(any(Transaction.class));
        verifyNoInteractions(cardService); // no balance update on declined
    }

    @Test
    void getHistory_shouldReturnMappedTransactions() {
        Transaction tx = new Transaction();
        tx.setCardId(cardId);
        tx.setType(TransactionType.SPEND);
        tx.setAmount(BigDecimal.valueOf(50));
        tx.setBalance(BigDecimal.valueOf(150));
        tx.markSuccess();

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(activeCard));
        when(transactionRepository.findAllByCardIdOrderByCreatedAtDesc(cardId)).thenReturn(List.of(tx));

        List<TransactionDetail> history = transactionService.getHistory(cardId);

        assertThat(history).hasSize(1);
        assertThat(history.get(0).type()).isEqualTo("SPEND");
        assertThat(history.get(0).amount()).isEqualByComparingTo("50");
    }

    @Test
    void topUp_shouldThrowIfAmountInvalid() {
        AmountRequest request = new AmountRequest(BigDecimal.ZERO);

        assertThatThrownBy(() -> transactionService.topUp(cardId, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Amount must be > 0");

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void spend_shouldThrowIfAmountInvalid() {
        AmountRequest request = new AmountRequest(BigDecimal.valueOf(-5));

        assertThatThrownBy(() -> transactionService.spend(cardId, request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Amount must be > 0");

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void topUp_shouldThrowIfCardNotFound() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        AmountRequest request = new AmountRequest(BigDecimal.valueOf(100));

        assertThatThrownBy(() -> transactionService.topUp(cardId, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Card is not ACTIVE");
    }

    @Test
    void spend_shouldThrowIfCardInactive() {
        Card closedCard = new Card();
        closedCard.setId(cardId);
        closedCard.setStatus(CardStatus.CLOSED);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(closedCard));

        AmountRequest request = new AmountRequest(BigDecimal.valueOf(10));

        assertThatThrownBy(() -> transactionService.spend(cardId, request))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Card is not ACTIVE");
    }

    @Test
    void getHistory_shouldThrowIfCardInactive() {
        Card closedCard = new Card();
        closedCard.setId(cardId);
        closedCard.setStatus(CardStatus.CLOSED);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(closedCard));

        assertThatThrownBy(() -> transactionService.getHistory(cardId))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Card is not ACTIVE");
    }
}
