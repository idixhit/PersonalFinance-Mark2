package com.finance.personal_finance.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private double amount;
    private String type;
    private String category;
    private LocalDate date;

    private String userEmail; // 🔥 IMPORTANT
}