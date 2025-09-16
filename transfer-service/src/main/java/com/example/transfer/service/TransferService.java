package com.example.transfer.service;

import com.example.transfer.model.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TransferService {

    private final RestTemplate restTemplate;
    private final String accountServiceUrl;

    public TransferService(RestTemplate restTemplate,
                           @Value("${account.service.url}") String accountServiceUrl) {
        this.restTemplate = restTemplate; // injected by Spring
        this.accountServiceUrl = accountServiceUrl;
    }

    public void transfer(Long fromId, Long toId, Double amount) {
        System.out.println(" service: "+ amount);
        System.out.println(" accountServiceUrl: "+ accountServiceUrl);
        System.out.println(" fromId: "+ fromId);
        Account sender = restTemplate.getForObject(accountServiceUrl + "/accounts/" + fromId, Account.class);
        System.out.println("received 1 " );
        Account receiver = restTemplate.getForObject(accountServiceUrl + "/accounts/" + toId, Account.class);
        System.out.println("received 2 " );

        if (sender == null || receiver == null) throw new RuntimeException("Invalid account ID");
        if (sender.getOpeningAmount() < amount) throw new RuntimeException("Insufficient funds");
        System.out.println("received 1 " + sender.getOpeningAmount());
        System.out.println("received 2 " + receiver.getOpeningAmount());
        // Deduct from sender
        sender.setOpeningAmount(sender.getOpeningAmount() - amount);
        System.out.println("setOpeningAmount " +amount);
        restTemplate.put(accountServiceUrl + "/accounts/" + sender.getId(), sender);
        System.out.println("resttempletecall " +sender.getId());

        try {
            // Add to receiver
            receiver.setOpeningAmount(receiver.getOpeningAmount() + amount);
            restTemplate.put(accountServiceUrl + "/accounts/" + receiver.getId(), receiver);
            receiver.setOpeningAmount(receiver.getOpeningAmount() + amount);
            System.out.println("resttempletecall for receiver " +receiver.getId());
        } catch (Exception e) {
            // Rollback sender if receiver update fails
            sender.setOpeningAmount(sender.getOpeningAmount() + amount);
            restTemplate.put(accountServiceUrl + "/accounts/" + sender.getId(), sender);
            throw new RuntimeException("Transfer failed, rollback performed: " + e.getMessage());
        }
    }
}
