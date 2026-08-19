package com.finshield.controller;

import com.finshield.model.Transaction;
import com.finshield.model.TransactionType;
import com.finshield.repository.TransactionRepository;
import com.finshield.service.FraudClient;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {
    private final TransactionRepository repository;
    private final FraudClient fraudClient;

    public TransactionController(TransactionRepository repository, FraudClient fraudClient) {
        this.repository = repository;
        this.fraudClient = fraudClient;
    }

    @GetMapping
    public List<Transaction> all() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    public Transaction create(@RequestBody Transaction tx) {
        if (tx.getType() == null) tx.setType(TransactionType.EXPENSE);

        Map<?, ?> result = fraudClient.analyze(tx);
        Object score = result.get("risk_score");
        Object suspicious = result.get("suspicious");

        if (score instanceof Number) tx.setRiskScore(((Number) score).intValue());
        if (suspicious instanceof Boolean) tx.setSuspicious((Boolean) suspicious);

        return repository.save(tx);
    }
}
