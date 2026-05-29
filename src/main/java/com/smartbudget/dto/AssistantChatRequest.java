package com.smartbudget.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssistantChatRequest(
        @NotBlank @Size(max = 120) String conversationId,
        @NotBlank @Size(max = 4000) String message
) {
}
