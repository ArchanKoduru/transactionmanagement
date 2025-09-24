package com.example.accounts.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponseDTO {
    private Long id;
    private String name;
    private String email;
    private Double openingAmount;
    private String accountType;
    private String phoneNumber;
    private LocalDate dob;
    private LocalDateTime createdAt;
    private List<TransactionResponse> transactions;
}
