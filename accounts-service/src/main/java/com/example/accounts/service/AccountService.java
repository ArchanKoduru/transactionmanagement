package com.example.accounts.service;

import com.example.accounts.dto.AccountRequestDTO;
import com.example.accounts.dto.AccountResponseDTO;
import com.example.accounts.exception.AccountNotFoundException;
import com.example.accounts.mapper.AccountMapper;
import com.example.accounts.model.Account;
import com.example.accounts.model.Transaction;
import com.example.accounts.dto.TransactionResponse;
import com.example.accounts.model.TransactionType;
import com.example.accounts.repository.AccountRepository;
import com.example.accounts.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository repository;
    private final TransactionRepository transactionRepository;

    private final AccountMapper mapper;

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO  dto) {
        // Use mapper
        Account account = mapper.toEntity(dto);
        account.setCreatedAt(LocalDateTime.now());

        Account saved = repository.save(account);

        // Create transaction
        Transaction transaction = Transaction.builder()
                .account(saved)
                .amount(dto.getOpeningAmount())
                .type(TransactionType.CREATE)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);
        saved.getTransactions().add(transaction);

        return mapper.toDto(saved);
    }

    public ResponseEntity<List<AccountResponseDTO>> getAccounts() {
        List<AccountResponseDTO> accounts = repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    public ResponseEntity<AccountResponseDTO> getAccountById(Long id) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return ResponseEntity.ok(mapper.toDto(account));
    }

    @Transactional
    public ResponseEntity<AccountResponseDTO> updateAccount(Long id, AccountRequestDTO dto) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        double oldAmount = account.getOpeningAmount();

        // Use MapStruct to update only non-null fields
        mapper.updateEntityFromDto(dto, account);

        Account saved = repository.save(account);

        // Log transaction if openingAmount changed
        if (dto.getOpeningAmount() != null && dto.getOpeningAmount() != oldAmount) {
            transactionRepository.save(Transaction.builder()
                    .account(saved)
                    .amount(saved.getOpeningAmount() - oldAmount)
                    .type(TransactionType.UPDATE)
                    .timestamp(LocalDateTime.now())
                    .build());
        }

        return ResponseEntity.ok(mapper.toDto(saved));
    }

    @Transactional
    public ResponseEntity<Void> deleteAccount(Long id) {
        if (!repository.existsById(id)) {
            throw new AccountNotFoundException(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public List<TransactionResponse> getTransactionHistory(Long accountId) {
        repository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // fetch transactions
        return transactionRepository.findByAccountId(accountId).stream()
                .map(mapper::toDto)
                .toList();
    }

}
