package com.smartbudget.dto;

import java.util.UUID;

public record AudioTranscriptionResponse(
        UUID id,
        String transcript
) {
}
