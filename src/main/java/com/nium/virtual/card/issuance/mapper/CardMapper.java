package com.nium.virtual.card.issuance.mapper;

import com.nium.virtual.card.issuance.model.request.CreateCardRequest;
import com.nium.virtual.card.issuance.model.response.CardDetail;
import com.nium.virtual.card.issuance.persistence.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class CardMapper {
    public static final CardMapper INSTANCE = Mappers.getMapper(CardMapper.class);

    @Mapping(target = "status", expression = "java(CardStatus.ACTIVE)")
    @Mapping(target = "balance", source = "initialBalance")
    @Mapping(target = "cardholderName", source = "cardholderName")
    public abstract Card toCardEntity(CreateCardRequest request);

    public abstract CardDetail toCardDetail(Card card);
}
