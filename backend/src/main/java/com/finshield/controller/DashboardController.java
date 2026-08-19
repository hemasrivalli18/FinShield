package com.finshield.controller;

import com.finshield.model.TransactionType;
import com.finshield.repository.TransactionRepository;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DashboardController {
    private final TransactionRepository repository;

    public DashboardController(TransactionRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        BigDecimal income = Optional.ofNullable(
            repository.sumAmountByType(TransactionType.INCOME)
        ).orElse(BigDecimal.ZERO);

        BigDecimal expenses = Optional.ofNullable(
            repository.sumAmountByType(TransactionType.EXPENSE)
        ).orElse(BigDecimal.ZERO);

        long suspicious = repository.findAll().stream()
            .filter(t -> t.isSuspicious()).count();

        return Map.of(
            "income", income,
            "expenses", expenses,
            "balance", income.subtract(expenses),
            "suspicious", suspicious
        );
    }
}
