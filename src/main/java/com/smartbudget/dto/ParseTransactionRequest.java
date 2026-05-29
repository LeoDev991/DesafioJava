package com.smartbudget.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ParseTransactionRequest(
        @NotBlank @Size(max = 1000) String message
) {
}
