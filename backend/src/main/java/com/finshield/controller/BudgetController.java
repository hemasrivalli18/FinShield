package com.finshield.controller;

import com.finshield.model.Budget;
import com.finshield.repository.BudgetRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/budget")
@CrossOrigin(origins = "*")
public class BudgetController {
    private final BudgetRepository repository;

    public BudgetController(BudgetRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Budget get(@RequestParam(defaultValue = "2026-08") String month) {
        return repository.findByMonthYear(month).orElseGet(() -> {
            Budget b = new Budget();
            b.setMonthYear(month);
            b.setAmount(java.math.BigDecimal.ZERO);
            return b;
        });
    }

    @PostMapping
    public Budget save(@RequestBody Budget budget) {
        Optional<Budget> old = repository.findByMonthYear(budget.getMonthYear());
        if (old.isPresent()) {
            Budget existing = old.get();
            existing.setAmount(budget.getAmount());
            return repository.save(existing);
        }
        return repository.save(budget);
    }
}
