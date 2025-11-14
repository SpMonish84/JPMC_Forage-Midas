package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.model.Incentive;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class IncentiveService {
    private final RestTemplate restTemplate;

    public IncentiveService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Double getIncentive(Transaction transaction) {
        try {
            String url = "http://localhost:8080/incentive";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("senderId", transaction.getSenderId());
            requestBody.put("recipientId", transaction.getRecipientId());
            requestBody.put("amount", transaction.getAmount());
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            Incentive response = restTemplate.postForObject(url, request, Incentive.class);
            
            if (response != null && response.getAmount() != null) {
                return response.getAmount();
            }
            
            return 0.0;
        } catch (Exception e) {
            // If incentive API is unavailable, return 0.0
            return 0.0;
        }
    }
}

