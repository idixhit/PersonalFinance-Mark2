package com.finance.personal_finance.repository;

import com.finance.personal_finance.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // 🔥 ADD THIS LINE
    List<Transaction> findByUserEmail(String userEmail);
}