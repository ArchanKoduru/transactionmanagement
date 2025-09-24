package com.example.accounts.controller;

import com.example.accounts.dto.AccountRequestDTO;
import com.example.accounts.dto.AccountResponseDTO;
import com.example.accounts.model.Account;
import com.example.accounts.dto.TransactionResponse;
import com.example.accounts.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService service;

    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(@Valid @RequestBody AccountRequestDTO dto) {
        AccountResponseDTO savedDto = service.createAccount(dto);
        return ResponseEntity.status(201).body(savedDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccount(@PathVariable Long id) {
        return service.getAccountById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(@PathVariable Long id,
                                           @Valid @RequestBody AccountRequestDTO dto) {
        return service.updateAccount(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        return service.deleteAccount(id);
    }

    @GetMapping
    public ResponseEntity<?> getAccounts() {
        return service.getAccounts();
    };

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTransactionHistory(id));
    }

}
