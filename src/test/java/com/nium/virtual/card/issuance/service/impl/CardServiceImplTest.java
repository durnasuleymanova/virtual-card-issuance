package com.nium.virtual.card.issuance.service.impl;

import com.nium.virtual.card.issuance.mapper.CardMapper;
import com.nium.virtual.card.issuance.model.enums.CardStatus;
import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.persistence.entity.Card;
import com.nium.virtual.card.issuance.persistence.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    // we will mock mapper using real singleton instance, so no @Mock here
    private final CardMapper mapper = CardMapper.INSTANCE;

    @InjectMocks
    private CardServiceImpl cardService;

    private Card cardEntity;
    private CardDetail cardDetail;
    private Long cardId;

    @BeforeEach
    void setUp() {
        cardId = 134352423323432L;
        cardEntity = new Card();
        cardEntity.setId(cardId);
        cardEntity.setCardholderName("Test User");
        cardEntity.setBalance(BigDecimal.valueOf(100));
        cardEntity.setStatus(CardStatus.ACTIVE);
        cardEntity.setCreatedAt(LocalDateTime.now());
        cardEntity.setExpireAt(LocalDateTime.now().plusYears(1));

        cardDetail = mapper.toCardDetail(cardEntity);
    }

    @Test
    void createCard_shouldSaveAndReturnDetail() {
        CreateCardRequest request = new CreateCardRequest("Test User", BigDecimal.valueOf(100));

        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card saved = invocation.getArgument(0);
            saved.setId(cardId);
            return saved;
        });

        CardDetail result = cardService.createCard(request);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(cardId);
        assertThat(result.cardholderName()).isEqualTo("Test User");
        assertThat(result.balance()).isEqualByComparingTo("100");
        assertThat(result.status()).isEqualTo(CardStatus.ACTIVE);

        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_shouldThrowIfBalanceNull() {
        CreateCardRequest request = new CreateCardRequest("Test User", null);

        assertThatThrownBy(() -> cardService.createCard(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Initial balance must be >= 0");

        verifyNoInteractions(cardRepository);
    }

    @Test
    void createCard_shouldThrowIfBalanceNegative() {
        CreateCardRequest request = new CreateCardRequest("Test User", BigDecimal.valueOf(-5));

        assertThatThrownBy(() -> cardService.createCard(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Initial balance must be >= 0");

        verifyNoInteractions(cardRepository);
    }

    @Test
    void getCard_shouldReturnCardDetail() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(cardEntity));

        CardDetail result = cardService.getCard(cardId);

        assertThat(result).isEqualTo(cardDetail);
        verify(cardRepository).findById(cardId);
    }

    @Test
    void getCard_shouldThrowIfNotFound() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCard(cardId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Card not found");
    }

    @Test
    void updateCardBalance_shouldUpdateAndSave() {
        BigDecimal newBalance = BigDecimal.valueOf(200);

        cardService.updateCardBalance(cardEntity, newBalance);

        assertThat(cardEntity.getBalance()).isEqualByComparingTo("200");
        verify(cardRepository).save(cardEntity);
    }

    @Test
    void updateCardStatus_shouldCloseExpiredCards() {
        Card expiredCard = new Card();
        expiredCard.setId(12312312324323423L);
        expiredCard.setStatus(CardStatus.ACTIVE);
        expiredCard.setExpireAt(LocalDateTime.now().minusDays(1));

        List<Card> expiredCards = List.of(expiredCard);

        when(cardRepository.findAllByExpireAtBeforeAndStatus(any(LocalDateTime.class), eq(CardStatus.ACTIVE)))
                .thenReturn(expiredCards);

        cardService.updateCardStatus();

        assertThat(expiredCard.getStatus()).isEqualTo(CardStatus.CLOSED);
        verify(cardRepository).saveAll(expiredCards);
    }
}
