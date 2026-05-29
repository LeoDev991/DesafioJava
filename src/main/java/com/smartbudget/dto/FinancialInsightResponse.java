package com.smartbudget.dto;

import java.time.YearMonth;

public record FinancialInsightResponse(
        YearMonth month,
        String insight
) {
}
