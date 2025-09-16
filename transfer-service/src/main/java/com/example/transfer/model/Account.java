package com.example.transfer.model;

import lombok.Data;

@Data
public class Account {
    private Long id;
    private String email;
    private String name;
    private Double openingAmount;
}
