package com.smartbudget.service;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.dto.TransactionResponse;
import com.smartbudget.entity.TransactionEntity;
import com.smartbudget.entity.TransactionSource;

public final class TransactionMapper {

    private TransactionMapper() {
    }

    static TransactionEntity toEntity(TransactionRequest request, TransactionSource source) {
        return TransactionEntity.builder()
                .type(request.type())
                .category(normalizeCategory(request.category()))
                .description(request.description().trim())
                .amount(request.amount())
                .occurredOn(request.occurredOn())
                .source(source)
                .build();
    }

    public static TransactionResponse toResponse(TransactionEntity entity) {
        return new TransactionResponse(
                entity.getId(),
                entity.getType(),
                entity.getCategory(),
                entity.getDescription(),
                entity.getAmount(),
                entity.getOccurredOn(),
                entity.getSource(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    static String normalizeCategory(String category) {
        var trimmed = category.trim();
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
    }
}
