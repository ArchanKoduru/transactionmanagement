package com.example.accounts.service;

import com.example.accounts.dto.AccountRequestDTO;
import com.example.accounts.dto.AccountResponseDTO;
import com.example.accounts.exception.AccountNotFoundException;
import com.example.accounts.mapper.AccountMapper;
import com.example.accounts.model.Account;
import com.example.accounts.model.AccountType;
import com.example.accounts.model.Transaction;
import com.example.accounts.repository.AccountRepository;
import com.example.accounts.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountMapper mapper;

    @InjectMocks
    private AccountService accountService;

    private AccountRequestDTO accountRequest;
    private Account account;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        accountRequest = new AccountRequestDTO();
        accountRequest.setEmail("test@email.com");
        accountRequest.setOpeningAmount(100.0);

        account = new Account();
        account.setId(1L);
        account.setEmail("test@email.com");
        account.setOpeningAmount(100.0);
        account.setAccountType(AccountType.SAVINGS);
        account.setName("Account_holder_name");
    }

    @Test
    void createAccount_shouldSaveAccountAndTransaction() {
        when(mapper.toEntity(accountRequest)).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(mapper.toDto(account)).thenReturn(null); // can mock DTO if needed

        accountService.createAccount(accountRequest);

        verify(accountRepository, times(1)).save(account);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void getAccountById_shouldThrow_whenNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountById(1L));
    }

    @Test
    void getAccountById_success() {
        // Prepare AccountResponseDTO (output DTO)
        AccountResponseDTO responseDto = new AccountResponseDTO();
        responseDto.setEmail(account.getEmail());
        responseDto.setName(account.getName());
        responseDto.setOpeningAmount(account.getOpeningAmount());
        responseDto.setAccountType(account.getAccountType().toString());

        // Mock repository and mapper
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(mapper.toDto(account)).thenReturn(responseDto);

        // Call service
        ResponseEntity<AccountResponseDTO> result = accountService.getAccountById(1L);

        // Assertions
        assertNotNull(result);
        assertEquals(200, result.getStatusCodeValue());
        assertNotNull(result.getBody());
        assertEquals("test@email.com", result.getBody().getEmail());
        assertEquals("Account_holder_name", result.getBody().getName());

        // Verify repository call
        verify(accountRepository, times(1)).findById(1L);
    }


    @Test
    void updateAccount_shouldLogTransaction_whenAmountChanged() {
        AccountRequestDTO updateDto = new AccountRequestDTO();
        updateDto.setOpeningAmount(150.0);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        accountService.updateAccount(1L, updateDto);

        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void deleteAccount_shouldThrow_whenNotFound() {
        when(accountRepository.existsById(1L)).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () -> accountService.deleteAccount(1L));
    }

    @Test
    void getTransactionHistory_shouldThrow_whenAccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getTransactionHistory(1L));
    }
}
