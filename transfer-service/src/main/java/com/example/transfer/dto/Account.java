package com.example.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Account {
    private Long id;
    private String name;
    private String email;

    @JsonProperty("openingAmount")  // match exact JSON field
    private Double openingAmount;

    private String accountType;
    private String phoneNumber;
    private LocalDate dob;
    private LocalDateTime createdAt;

    private List<Transaction> transactions;
}
