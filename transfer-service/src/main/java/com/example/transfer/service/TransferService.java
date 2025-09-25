package com.example.transfer.service;

import com.example.transfer.dto.Account;
import com.example.transfer.dto.TransferRequest;
import com.example.transfer.dto.TransferResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final RestTemplate restTemplate;

    @Value("${account.service.url}")
    private String accountServiceUrl;

    @Transactional
    public TransferResponse  transfer(TransferRequest request) {
        System.out.println(" accountServiceUrl: "+ accountServiceUrl);
        Account sender = restTemplate.getForObject(accountServiceUrl + "/accounts/" + request.getFromAccountId(), Account.class);
        System.out.println("received 1 " );
        Account receiver = restTemplate.getForObject(accountServiceUrl + "/accounts/" + request.getToAccountId(), Account.class);
        System.out.println("received 2 " );

        if (sender == null || receiver == null) throw new RuntimeException("Invalid account ID");
        if (sender.getOpeningAmount() < request.getAmount()) throw new RuntimeException("Insufficient funds");
        System.out.println("received 1 " + sender.getOpeningAmount());
        System.out.println("received 2 " + receiver.getOpeningAmount());
        // Deduct from sender
        sender.setOpeningAmount(sender.getOpeningAmount() - request.getAmount());
        System.out.println("setOpeningAmount " +request.getAmount());
        restTemplate.put(accountServiceUrl + "/accounts/" + sender.getId(), sender);

        try {
            // Add to receiver
            receiver.setOpeningAmount(receiver.getOpeningAmount() + request.getAmount());
            restTemplate.put(accountServiceUrl + "/accounts/" + receiver.getId(), receiver);
            receiver.setOpeningAmount(receiver.getOpeningAmount() + request.getAmount());
            System.out.println("resttempletecall for receiver " + receiver.getId());
        } catch (Exception e) {
            // Rollback sender if receiver update fails
            sender.setOpeningAmount(sender.getOpeningAmount() + request.getAmount());
            restTemplate.put(accountServiceUrl + "/accounts/" + sender.getId(), sender);
            throw new RuntimeException("Transfer failed, rollback performed: " + e.getMessage());
        }

        return new TransferResponse("SUCCESS", "Transfer completed successfully");
    }


    public Account getAccountByIdFromRest(Long accountId) {
        return restTemplate.getForObject(accountServiceUrl + "/accounts/" + accountId, Account.class);
    }

}
