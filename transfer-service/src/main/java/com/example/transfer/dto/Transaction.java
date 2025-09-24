package com.example.transfer.dto;


import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Transaction {
    private Long id;
    private Double amount;
    private String type;
    private LocalDateTime timestamp;
}
