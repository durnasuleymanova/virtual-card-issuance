package com.nium.virtual.card.issuance.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.nium.virtual.card.issuance.model.enums.CardStatus;
import com.nium.virtual.card.issuance.persistence.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findAllByExpireAtBeforeAndStatus(LocalDateTime now, CardStatus status);
}
