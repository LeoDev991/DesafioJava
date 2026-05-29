package com.smartbudget.dto;

import com.smartbudget.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ParsedTransaction(
        BigDecimal amount,
        String category,
        TransactionType type,
        String description,
        LocalDate occurredOn
) {
}
