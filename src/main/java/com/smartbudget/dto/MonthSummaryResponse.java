package com.smartbudget.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthSummaryResponse(
        YearMonth month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        List<CategorySummary> expensesByCategory
) {
    public record CategorySummary(String category, BigDecimal total) {
    }
}
