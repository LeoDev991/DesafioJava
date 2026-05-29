package com.smartbudget.dto;

import com.smartbudget.entity.TransactionSource;
import com.smartbudget.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        TransactionType type,
        String category,
        String description,
        BigDecimal amount,
        LocalDate occurredOn,
        TransactionSource source,
        Instant createdAt,
        Instant updatedAt
) {
}
