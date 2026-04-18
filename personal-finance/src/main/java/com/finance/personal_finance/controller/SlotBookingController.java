package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.SlotBooking;
import com.finance.personal_finance.repository.SlotBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/slots")
@CrossOrigin(origins = "http://localhost:3000")
public class SlotBookingController {

    @Autowired
    private SlotBookingRepository repo;

    // ⏰ FIXED SLOT TIMES
    private final List<String> SLOT_TIMES = List.of("09:00", "12:00", "15:00");

    private final int MAX_CAPACITY = 10;

    // 🔥 GET AVAILABLE SLOTS
   @GetMapping("/available")
public List<Map<String, Object>> getAvailableSlots(
        @RequestParam String date,
        @RequestParam String branch,
        @RequestParam String service
) {

    LocalDate selectedDate = LocalDate.parse(date);

    List<Map<String, Object>> response = new ArrayList<>();

    for (String slot : SLOT_TIMES) {

        long booked = repo.countByDateAndTimeSlotAndBranchAndService(
                selectedDate, slot, branch, service
        );

        int available = MAX_CAPACITY - (int) booked;

        Map<String, Object> data = new HashMap<>();
        data.put("time", slot);
        data.put("available", available);

        response.add(data);
    }

    return response;
}

    // 🔥 BOOK SLOT
  @PostMapping("/book")
public String bookSlot(@RequestBody SlotBooking booking) {

    long booked = repo.countByDateAndTimeSlotAndBranchAndService(
            booking.getDate(),
            booking.getTimeSlot(),
            booking.getBranch(),
            booking.getService()
    );

    if (booked >= MAX_CAPACITY) {
        return "Slot Full ❌";
    }

    repo.save(booking);

    return "Slot Booked ✅";
}
@GetMapping("/my")
public List<SlotBooking> getMyBookings(@RequestParam String email) {
    return repo.findByEmail(email);
}
@DeleteMapping("/cancel/{id}")
public String cancelBooking(@PathVariable Long id) {
    repo.deleteById(id);
    return "Booking Cancelled ❌";
}
}