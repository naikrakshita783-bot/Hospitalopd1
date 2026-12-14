package com.hospital.opd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootApplication
@RestController
@RequestMapping("/api/tokens")
@CrossOrigin(origins = "*")
public class OpdApplication {

    private final List<Token> tokenQueue = new ArrayList<>();
    private final AtomicInteger tokenCounter = new AtomicInteger(100);

    public static void main(String[] args) {
        SpringApplication.run(OpdApplication.class, args);
    }

    // Get all tokens in queue
    @GetMapping
    public List<Token> getAllTokens() {
        return tokenQueue;
    }

    // Add a new token to queue
    @PostMapping
    public Token addToken(@RequestBody TokenRequest request) {
        int nextNumber = tokenCounter.incrementAndGet();
        Token newToken = new Token(
                nextNumber,
                request.getPatientName(),
                request.getDepartment(),
                "WAITING"
        );
        tokenQueue.add(newToken);
        return newToken;
    }

    // Update token status (e.g., IN_PROGRESS or COMPLETED)
    @PutMapping("/{tokenNumber}/status")
    public Token updateStatus(@PathVariable int tokenNumber, @RequestParam String status) {
        for (Token t : tokenQueue) {
            if (t.getTokenNumber() == tokenNumber) {
                t.setStatus(status);
                return t;
            }
        }
        return null;
    }

    // Delete or remove token
    @DeleteMapping("/{tokenNumber}")
    public void removeToken(@PathVariable int tokenNumber) {
        tokenQueue.removeIf(t -> t.getTokenNumber() == tokenNumber);
    }

    // Request DTO
    public static class TokenRequest {
        private String patientName;
        private String department;

        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
    }

    // Token Model
    public static class Token {
        private int tokenNumber;
        private String patientName;
        private String department;
        private String status;

        public Token(int tokenNumber, String patientName, String department, String status) {
            this.tokenNumber = tokenNumber;
            this.patientName = patientName;
            this.department = department;
            this.status = status;
        }

        public int getTokenNumber() { return tokenNumber; }
        public String getPatientName() { return patientName; }
        public String getDepartment() { return department; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}

