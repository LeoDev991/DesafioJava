package com.smartbudget.ai;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.dto.TransactionResponse;
import com.smartbudget.entity.TransactionSource;
import com.smartbudget.entity.TransactionType;
import com.smartbudget.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Component
@RequiredArgsConstructor
public class FinanceAssistantTools {

    private final TransactionService transactionService;

    @Tool(name = "salvarTransacao", description = "Salva uma transacao financeira informada pelo usuario")
    public TransactionResponse saveTransaction(
            @ToolParam(description = "Tipo da transacao: INCOME para receita ou EXPENSE para despesa") TransactionType type,
            @ToolParam(description = "Categoria curta da transacao") String category,
            @ToolParam(description = "Descricao curta da transacao") String description,
            @ToolParam(description = "Valor positivo em reais") BigDecimal amount,
            @ToolParam(description = "Data da transacao em ISO-8601, por exemplo 2026-05-29") String occurredOn
    ) {
        var request = new TransactionRequest(type, category, description, amount, LocalDate.parse(occurredOn));
        return transactionService.create(request, TransactionSource.AI);
    }

    @Tool(name = "listarGastosMes", description = "Lista o resumo de gastos do mes informado no formato yyyy-MM")
    public Object listMonthExpenses(@ToolParam(description = "Mes no formato yyyy-MM") String month) {
        return transactionService.monthSummary(YearMonth.parse(month));
    }

    @Tool(name = "resumoFinanceiro", description = "Retorna o resumo financeiro do mes informado no formato yyyy-MM")
    public Object financialSummary(@ToolParam(description = "Mes no formato yyyy-MM") String month) {
        return transactionService.monthSummary(YearMonth.parse(month));
    }

    @Tool(name = "buscarMaiorDespesa", description = "Busca a maior despesa do mes informado no formato yyyy-MM")
    public TransactionResponse biggestExpense(@ToolParam(description = "Mes no formato yyyy-MM") String month) {
        return transactionService.biggestExpense(YearMonth.parse(month));
    }
}
