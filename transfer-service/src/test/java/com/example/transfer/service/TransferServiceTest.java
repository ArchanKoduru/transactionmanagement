package com.example.transfer.service;

import com.example.transfer.dto.Account;
import com.example.transfer.dto.TransferRequest;
import com.example.transfer.dto.TransferResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "account.service.url=http://localhost:8080")
class TransferServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TransferService transferService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void transfer_successful() {
        // Prepare mock accounts
        Account sender = new Account();
        sender.setId(1L);
        sender.setOpeningAmount(1000.0);

        Account receiver = new Account();
        receiver.setId(2L);
        receiver.setOpeningAmount(500.0);

        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(200.0);

        // Mock RestTemplate calls
        when(restTemplate.getForObject("http://localhost:8080/accounts/1", Account.class)).thenReturn(sender);
        when(restTemplate.getForObject("http://localhost:8080/accounts/2", Account.class)).thenReturn(receiver);

        // Execute transfer
        TransferResponse response = transferService.transfer(request);

        // Verify results
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());

        // Verify RestTemplate PUT calls
        verify(restTemplate).put("http://localhost:8080/accounts/1", sender);
        verify(restTemplate).put("http://localhost:8080/accounts/2", receiver);

        // Check balances updated
        assertEquals(800.0, sender.getOpeningAmount());
        assertEquals(700.0, receiver.getOpeningAmount());
    }

    @Test
    void transfer_insufficientFunds_shouldThrow() {
        Account sender = new Account();
        sender.setId(1L);
        sender.setOpeningAmount(100.0);

        Account receiver = new Account();
        receiver.setId(2L);
        receiver.setOpeningAmount(500.0);

        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(200.0);

        when(restTemplate.getForObject("http://localhost:8080/accounts/1", Account.class)).thenReturn(sender);
        when(restTemplate.getForObject("http://localhost:8080/accounts/2", Account.class)).thenReturn(receiver);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> transferService.transfer(request));
        assertEquals("Insufficient funds", ex.getMessage());
    }

    @Test
    void transfer_invalidAccount_shouldThrow() {
        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(100.0);

        when(restTemplate.getForObject("http://localhost:8080/accounts/1", Account.class)).thenReturn(null);
        when(restTemplate.getForObject("http://localhost:8080/accounts/2", Account.class)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> transferService.transfer(request));
        assertEquals("Invalid account ID", ex.getMessage());
    }
}
