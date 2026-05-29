package com.smartbudget.ai;

import com.smartbudget.dto.AssistantChatRequest;
import com.smartbudget.dto.AssistantChatResponse;
import com.smartbudget.dto.FinancialInsightResponse;
import com.smartbudget.dto.ParseTransactionRequest;
import com.smartbudget.dto.ParsedTransaction;
import com.smartbudget.entity.AiInteractionKind;
import com.smartbudget.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AssistantService {

    private final ChatClient chatClient;
    private final FinanceAssistantTools financeAssistantTools;
    private final AiInteractionService aiInteractionService;
    private final TransactionService transactionService;

    @Transactional
    public AssistantChatResponse chat(AssistantChatRequest request) {
        String answer = chatClient.prompt()
                .system(FinancePrompts.SYSTEM_PROMPT)
                .user(request.message())
                .tools(financeAssistantTools)
                .call()
                .content();

        aiInteractionService.record(
                request.conversationId(),
                AiInteractionKind.CHAT,
                request.message(),
                answer,
                Map.of("toolCalling", true)
        );
        return new AssistantChatResponse(request.conversationId(), answer, Instant.now());
    }

    @Transactional
    public ParsedTransaction parse(ParseTransactionRequest request) {
        ParsedTransaction parsed = chatClient.prompt()
                .system(FinancePrompts.SYSTEM_PROMPT)
                .user(user -> user.text(FinancePrompts.PARSE_TRANSACTION_PROMPT)
                        .param("today", LocalDate.now().toString())
                        .param("message", request.message()))
                .call()
                .entity(ParsedTransaction.class);

        aiInteractionService.record(
                "transaction-parser",
                AiInteractionKind.PARSE_TRANSACTION,
                request.message(),
                parsed.toString(),
                Map.of("structuredOutput", true)
        );
        return parsed;
    }

    @Transactional(readOnly = true)
    public FinancialInsightResponse insights(YearMonth month) {
        var summary = transactionService.monthSummary(month);
        String insight = chatClient.prompt()
                .system(FinancePrompts.SYSTEM_PROMPT)
                .user(user -> user.text(FinancePrompts.INSIGHT_PROMPT)
                        .param("summary", summary.toString()))
                .call()
                .content();
        return new FinancialInsightResponse(month, insight);
    }
}
