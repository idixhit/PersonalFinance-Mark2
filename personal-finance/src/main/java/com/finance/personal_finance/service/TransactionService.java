package com.finance.personal_finance.service;

import com.finance.personal_finance.model.Transaction;
import com.finance.personal_finance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository repo;

    public List<Transaction> getAll() {
        return repo.findAll();
    }

    public Transaction save(Transaction t) {
        return repo.save(t);
    }
    public List<Transaction> getByUser(String email) {
    return repo.findByUserEmail(email);
}
}