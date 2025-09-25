package com.example.transfer.controller;

import com.example.transfer.dto.Account;
import com.example.transfer.dto.TransferRequest;
import com.example.transfer.service.TransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class TransferControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @SpyBean  // Use Spy to call real service but mock REST calls
    private TransferService transferService;

    @Autowired
    private RestTemplate restTemplate; // injected in TransferService

    private Account sender;
    private Account receiver;

    @BeforeEach
    void setup() {
        // Setup sender account
        sender = new Account();
        sender.setId(1L);
        sender.setName("John Doe");
        sender.setEmail("john@example.com");
        sender.setOpeningAmount(1000.0);
        sender.setAccountType("SAVINGS");
        sender.setCreatedAt(LocalDateTime.now());
        sender.setDob(LocalDate.of(1990, 1, 1));

        // Setup receiver account
        receiver = new Account();
        receiver.setId(2L);
        receiver.setName("Jane Doe");
        receiver.setEmail("jane@example.com");
        receiver.setOpeningAmount(500.0);
        receiver.setAccountType("CURRENT");
        receiver.setCreatedAt(LocalDateTime.now());
        receiver.setDob(LocalDate.of(1995, 5, 15));

        // Mock the REST calls in the service
        doReturn(sender).when(transferService)
                .getAccountByIdFromRest(anyLong()); // we will add helper in service for test
        doReturn(receiver).when(transferService)
                .getAccountByIdFromRest(anyLong());
    }

    @Test
    void transfer_success() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(200.0);

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Transfer successful"));
    }

    @Test
    void transfer_insufficientFunds_shouldFail() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromAccountId(1L);
        request.setToAccountId(2L);
        request.setAmount(2000.0); // more than sender balance

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient funds"));
    }

    @Test
    void transfer_invalidAccount_shouldFail() throws Exception {
        doReturn(null).when(transferService).getAccountByIdFromRest(999L);

        TransferRequest request = new TransferRequest();
        request.setFromAccountId(999L);
        request.setToAccountId(2L);
        request.setAmount(50.0);

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid account ID"));
    }
}
