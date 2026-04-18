package com.finance.personal_finance.repository;

import com.finance.personal_finance.model.SlotBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List; // ✅ ADD THIS IMPORT

public interface SlotBookingRepository extends JpaRepository<SlotBooking, Long> {

    long countByDateAndTimeSlotAndBranchAndService(
        LocalDate date,
        String timeSlot,
        String branch,
        String service
    );

    // 🔥 ADD THIS HERE
    List<SlotBooking> findByEmail(String email);
}