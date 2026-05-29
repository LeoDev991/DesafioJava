package com.smartbudget.dto;

import java.util.UUID;

public record SpeechResponse(
        UUID id,
        String contentType,
        String downloadUrl
) {
}
