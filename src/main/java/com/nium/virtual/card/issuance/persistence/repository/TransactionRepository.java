package com.nium.virtual.card.issuance.persistence.repository;

import java.util.List;

import com.nium.virtual.card.issuance.persistence.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllByCardIdOrderByCreatedAtDesc(Long cardId);
}
