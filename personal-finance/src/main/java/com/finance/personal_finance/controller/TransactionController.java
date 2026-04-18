package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.Transaction;
import com.finance.personal_finance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@CrossOrigin(origins = "http://localhost:3000")
public class TransactionController {

    @Autowired
    private TransactionRepository repo;

    // 🔥 GET USER-SPECIFIC TRANSACTIONS
    @GetMapping("/{email}")
    public List<Transaction> getByUser(@PathVariable String email) {
        return repo.findByUserEmail(email);
    }

    // (Optional) Add manual transaction
    @PostMapping
    public Transaction add(@RequestBody Transaction t) {
        return repo.save(t);
    }
}