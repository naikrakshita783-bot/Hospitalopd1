package com.example.opd; // <-- KEEP YOUR EXISTING PACKAGE NAME HERE

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class OpdController {

    private final List<Map<String, Object>> queue = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger tokenCounter = new AtomicInteger(100);

    // 1. Pre-loaded Departments so the dropdown is never empty
    @GetMapping("/departments")
    public List<String> getDepartments() {
        return Arrays.asList(
            "General Medicine",
            "Cardiology",
            "Orthopedics",
            "Pediatrics",
            "ENT",
            "Dermatology"
        );
    }

    // 2. Book Appointment & Generate Token
    @PostMapping("/book")
    public Map<String, Object> bookAppointment(@RequestBody Map<String, String> booking) {
        int tokenNumber = tokenCounter.incrementAndGet();
        
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("token", "OPD-" + tokenNumber);
        record.put("patientName", booking.get("patientName"));
        record.put("mobile", booking.get("mobile"));
        record.put("department", booking.get("department"));
        record.put("date", booking.get("date"));
        record.put("timeSlot", booking.get("timeSlot"));
        record.put("status", "Waiting");

        queue.add(record);
        return record;
    }

    // 3. View Live Queue (All booked appointments)
    @GetMapping("/queue")
    public List<Map<String, Object>> getQueue() {
        return queue;
    }
}

