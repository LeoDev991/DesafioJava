package com.smartbudget.dto;

import java.time.Instant;

public record AssistantChatResponse(
        String conversationId,
        String answer,
        Instant createdAt
) {
}
