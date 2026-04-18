package com.finance.personal_finance.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class SlotBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String bank;     // NEW
    private String branch;   // NEW
    private String service;  // NEW

    private LocalDate date;
    private String timeSlot;

    // getters & setters
    public Long getId() { return id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBank() { return bank; }
    public void setBank(String bank) { this.bank = bank; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
}