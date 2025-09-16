package com.example.accounts.service;

import com.example.accounts.model.Account;
import com.example.accounts.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Account createAccount(Account account) {
        return repository.save(account);
    }

    public List<Account> getAccounts() {
        return repository.findAll();
    }

    public Optional<Account> getAccountById(Long id) {
        return repository.findById(id);
    }

    public Account updateAccount(Long id, Account accountDetails) {
        return repository.findById(id)
                .map(account -> {
                    account.setEmail(accountDetails.getEmail());
                    account.setName(accountDetails.getName());
                    account.setOpeningAmount(accountDetails.getOpeningAmount());
                    return repository.save(account);
                })
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
    }

    public void deleteAccount(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Account not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
