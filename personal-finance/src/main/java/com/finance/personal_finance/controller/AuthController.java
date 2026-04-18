package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.User;
import com.finance.personal_finance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserRepository repo;

  @PostMapping("/register")
public ResponseEntity<?> register(@RequestBody User user) {

    User existing = repo.findByEmail(user.getEmail());

    if (existing != null) {
        return ResponseEntity.status(400).body("User already exists");
    }

    repo.save(user);

    return ResponseEntity.ok("Registered successfully");
}

    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody User user) {

    User existing = repo.findByEmail(user.getEmail());

    if (existing == null) {
        return ResponseEntity.status(401).body("User not found");
    }

    if (!existing.getPassword().equals(user.getPassword())) {
        return ResponseEntity.status(401).body("Invalid password");
    }

    return ResponseEntity.ok(existing.getEmail());
}
}