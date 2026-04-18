package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.Transaction;
import com.finance.personal_finance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class DashboardController {

    @Autowired
    private TransactionRepository repo;

    @GetMapping("/{email}")
    public Map<String, Object> getSummary(@PathVariable String email) {

        List<Transaction> list = repo.findByUserEmail(email);

        double income = 0;
        double expense = 0;

        for (Transaction t : list) {
            if ("credit".equalsIgnoreCase(t.getType())) {
                income += t.getAmount();
            } else {
                expense += t.getAmount();
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("income", income);
        res.put("expense", expense);

        return res;
    }
}