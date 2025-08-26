package com.nium.virtual.card.issuance.mapper;

import com.nium.virtual.card.issuance.model.response.TransactionDetail;
import com.nium.virtual.card.issuance.persistence.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, unmappedSourcePolicy = ReportingPolicy.IGNORE)
public abstract class TransactionMapper {
    public static final TransactionMapper INSTANCE = Mappers.getMapper(TransactionMapper.class);

    public abstract TransactionDetail toTransactionDetail(Transaction transaction);
}
