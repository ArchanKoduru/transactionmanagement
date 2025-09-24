package com.example.transfer.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransferRequest {

    @NotNull(message = "From Account ID is required")
    private Long fromAccountId;

    @NotNull(message = "To Account ID is required")
    private Long toAccountId;

    @Min(value = 1, message = "Transfer amount must be >= 1")
    private double amount;
}

