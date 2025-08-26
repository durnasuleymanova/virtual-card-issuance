package com.nium.virtual.card.issuance.service.impl;

import java.math.BigDecimal;
import java.util.List;

import com.nium.virtual.card.issuance.logging.LogExecution;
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
import com.nium.virtual.card.issuance.service.TransactionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TransactionServiceImpl implements TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);
    private final CardService cardService;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final Counter declinedCounter;
    private final CardRepository cardRepository;

    public TransactionServiceImpl(
        CardService cardService,
        TransactionRepository transactionRepository,
        MeterRegistry registry,
        CardRepository cardRepository
    ) {
        this.cardService = cardService;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = TransactionMapper.INSTANCE;
        this.declinedCounter = Counter.builder("cards.transactions.declined.total")
                                      .description("Count of declined tx")
                                      .register(registry);
        this.cardRepository = cardRepository;
    }

    @LogExecution("topUp")
    @Override
    @Transactional
    public TransactionDetail topUp(
        Long cardId,
        AmountRequest request
    ) {
        validateAmount(request.amount());
        Card card = cardRepository.findById(cardId).orElse(null);
        validateCard(card);

        Transaction tx = new Transaction();
        tx.setCardId(cardId);
        tx.setType(TransactionType.TOPUP);
        tx.setAmount(request.amount());

        try {

            BigDecimal balance = card.getBalance().add(request.amount());

            cardService.updateCardBalance(card, card.getBalance().add(request.amount()));

            tx.setBalance(balance);
            tx.markSuccess();
            transactionRepository.save(tx);
            return transactionMapper.toTransactionDetail(tx);
        } catch (Exception e) {
            tx.markDeclined();
            declinedCounter.increment();
            transactionRepository.save(tx);
        }
        return null;

    }

    @Transactional
    @LogExecution("spend")
    @Override
    public TransactionDetail spend(
        Long cardId,
        AmountRequest request
    ) {
        validateAmount(request.amount());
        Card card = cardRepository.findById(cardId).orElse(null);
        validateCard(card);

        Transaction tx = new Transaction();
        tx.setCardId(cardId);
        tx.setType(TransactionType.SPEND);
        tx.setAmount(request.amount());

        if (card.getBalance().compareTo(request.amount()) < 0) {
            declinedCounter.increment();
            tx.markDeclined();
            tx.setBalance(card.getBalance());
            tx = transactionRepository.save(tx);
            return transactionMapper.toTransactionDetail(tx);
        }

        try {
            BigDecimal balance = card.getBalance().subtract(request.amount());
            cardService.updateCardBalance(card, balance);

            tx.setBalance(balance);
            tx.markSuccess();
            tx = transactionRepository.save(tx);
            return transactionMapper.toTransactionDetail(tx);
        } catch (Exception e) {
            declinedCounter.increment();
            tx.markDeclined();
            tx = transactionRepository.save(tx);
            return transactionMapper.toTransactionDetail(tx);
        }
    }

    @LogExecution("getHistory")
    @Override
    public List<TransactionDetail> getHistory(
        Long cardId
    ) {
        Card card = cardRepository.findById(cardId).orElse(null);
        validateCard(card);
        List<Transaction> transactions = transactionRepository.findAllByCardIdOrderByCreatedAtDesc(card.getId());
        return transactions.stream().map(transactionMapper::toTransactionDetail).toList();
    }

    private void validateCard(Card card) {
        if (card == null || card.getStatus() != CardStatus.ACTIVE) {
            log.error("Card is not present or ACTIVE");
            throw new IllegalStateException("Card is not ACTIVE");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("Amount is not valid {}", amount);
            throw new IllegalArgumentException("Amount must be > 0");
        }
    }
}
