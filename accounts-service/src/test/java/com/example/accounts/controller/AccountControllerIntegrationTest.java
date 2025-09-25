package com.example.accounts.controller;

import com.example.accounts.dto.AccountRequestDTO;
import com.example.accounts.model.Account;
import com.example.accounts.model.AccountType;
import com.example.accounts.model.Transaction;
import com.example.accounts.model.TransactionType;
import com.example.accounts.repository.AccountRepository;
import com.example.accounts.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // H2 in-memory DB
@Transactional  // rollback after each test
public class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private Account savedAccount;

    @BeforeEach
    void setup() {
        // Clean DB before each test
        transactionRepository.deleteAll();
        accountRepository.deleteAll();

        // Create sample account
        savedAccount = Account.builder()
                .name("Account Name")
                .email("accountname@example.com")
                .phoneNumber("1234567890")
                .dob(LocalDate.of(1990, 1, 1))
                .accountType(AccountType.SAVINGS)
                .openingAmount(1000.0)
                .createdAt(LocalDateTime.now())
                .build();

        savedAccount = accountRepository.save(savedAccount);

        // Add a sample transaction
        Transaction transaction = Transaction.builder()
                .account(savedAccount)
                .amount(1000.0)
                .type(TransactionType.CREATE)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);
    }

    @Test
    void getAccount_notFound_shouldReturn404() throws Exception {
        mockMvc.perform(get("/accounts/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAccountById_success() throws Exception {
        mockMvc.perform(get("/accounts/{id}", savedAccount.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("accountname@example.com"))
                .andExpect(jsonPath("$.name").value("Account Name"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"));
    }

    @Test
    void createAccount_success() throws Exception {
        AccountRequestDTO dto = AccountRequestDTO.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .phoneNumber("0987654321")
                .dob(LocalDate.of(1995, 5, 15))
                .accountType(AccountType.CURRENT)
                .openingAmount(500.0)
                .build();

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("jane@example.com"))
                .andExpect(jsonPath("$.accountType").value("CURRENT"));
    }

    @Test
    void createAccount_duplicateEmail_shouldFail() throws Exception {
        AccountRequestDTO dto = AccountRequestDTO.builder()
                .name("Duplicate Account")
                .email("accountname@example.com") // same as savedAccount
                .phoneNumber("1122334455")
                .dob(LocalDate.of(1992, 2, 2))
                .accountType(AccountType.SAVINGS)
                .openingAmount(200.0)
                .build();

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_validationError_shouldFail() throws Exception {
        AccountRequestDTO dto = new AccountRequestDTO(); // missing required fields

        mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transactionHistory_success() throws Exception {
        mockMvc.perform(get("/accounts/{id}/transactions", savedAccount.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1))); // one CREATE transaction
    }
}
