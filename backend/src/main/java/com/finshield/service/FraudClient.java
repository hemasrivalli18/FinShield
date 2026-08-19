package com.finshield.service;

import com.finshield.model.Transaction;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class FraudClient {
    private final RestTemplate restTemplate = new RestTemplate();

    public Map<?, ?> analyze(Transaction tx) {
        try {
            Map<String, Object> body = Map.of(
                "amount", tx.getAmount(),
                "location", tx.getLocation() == null ? "" : tx.getLocation(),
                "category", tx.getCategory()
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                "http://localhost:5000/analyze",
                new HttpEntity<>(body, headers),
                Map.class
            );
            return response.getBody();
        } catch (Exception e) {
            return Map.of("risk_score", 0, "suspicious", false, "reason", "Fraud service unavailable");
        }
    }
}
