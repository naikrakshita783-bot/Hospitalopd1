package com.hospital.opd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@SpringBootApplication
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class OpdApplication {

    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();
    private final Map<String, String> otpStore = new ConcurrentHashMap<>();
    private final HospitalSettings settings = new HospitalSettings(
            "MediFlow Multispeciality Hospital",
            "Compassionate Care • Zero Wait Time",
            "MG Road, Bengaluru, Karnataka",
            "+91 80 4123 9876",
            7
    );

    private final List<Doctor> doctors = new CopyOnWriteArrayList<>();
    private final List<Token> tokenQueue = Collections.synchronizedList(new ArrayList<>());
    private final List<NotificationLog> notifications = new CopyOnWriteArrayList<>();

    private final Map<String, AtomicInteger> deptCounters = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    private final AtomicInteger docIdGenerator = new AtomicInteger(1);

    public OpdApplication() {
        users.put("admin@mediflow.com", new UserAccount(
                "Dr. Rajesh Kumar", "admin@mediflow.com", "9876543210", "admin123", "ADMIN"
        ));
        doctors.add(new Doctor(docIdGenerator.getAndIncrement(), "Dr. Ananya Rao", "General Medicine", "Room 101", true));
        doctors.add(new Doctor(docIdGenerator.getAndIncrement(), "Dr. Vikram Nair", "Cardiology", "Room 204", true));
        doctors.add(new Doctor(docIdGenerator.getAndIncrement(), "Dr. Karthik Shetty", "Orthopedics", "Room 105", true));
        doctors.add(new Doctor(docIdGenerator.getAndIncrement(), "Dr. Meera Kulkarni", "Pediatrics", "Room 108", true));
    }

    public static void main(String[] args) {
        SpringApplication.run(OpdApplication.class, args);
    }
    // ==================== AUTHENTICATION ====================

    @PostMapping("/auth/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody UserAccount req) {
        Map<String, Object> res = new HashMap<>();
        if (req.getEmail() == null || req.getEmail().trim().isEmpty() ||
            req.getPassword() == null || req.getPassword().trim().isEmpty()) {
            res.put("success", false);
            res.put("message", "Email and password are required.");
            return ResponseEntity.badRequest().body(res);
        }

        String email = req.getEmail().toLowerCase().trim();
        if (users.containsKey(email)) {
            res.put("success", false);
            res.put("message", "Email already registered!");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(res);
        }

        req.setEmail(email);
        req.setRole("STAFF");
        users.put(email, req);

        res.put("success", true);
        res.put("user", req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        Map<String, Object> res = new HashMap<>();
        String email = req.getOrDefault("email", "").toLowerCase().trim();
        String password = req.getOrDefault("password", "");

        UserAccount user = users.get(email);
        if (user != null && Objects.equals(user.getPassword(), password)) {
            res.put("success", true);
            res.put("user", user);
            return ResponseEntity.ok(res);
        } else {
            res.put("success", false);
            res.put("message", "Invalid email or password.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
        }
    }

    @PostMapping("/auth/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, String> req) {
        Map<String, Object> res = new HashMap<>();
        String email = req.getOrDefault("email", "").toLowerCase().trim();

        if (!users.containsKey(email)) {
            res.put("success", false);
            res.put("message", "No account found with this email.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
        }

        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        otpStore.put(email, otp);
        logNotification("EMAIL / SMS", email, "Password Reset OTP: " + otp);

        res.put("success", true);
        res.put("otp", otp);
        res.put("message", "OTP sent to " + email);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/auth/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> req) {
        Map<String, Object> res = new HashMap<>();
        String email = req.getOrDefault("email", "").toLowerCase().trim();
        String otp = req.getOrDefault("otp", "").trim();
        String newPassword = req.getOrDefault("newPassword", "");

        if (newPassword.trim().isEmpty()) {
            res.put("success", false);
            res.put("message", "New password cannot be empty.");
            return ResponseEntity.badRequest().body(res);
        }

        if (otp.equals(otpStore.get(email)) && users.containsKey(email)) {
            users.get(email).setPassword(newPassword);
            otpStore.remove(email);
            res.put("success", true);
            res.put("message", "Password updated successfully!");
            return ResponseEntity.ok(res);
        } else {
            res.put("success", false);
            res.put("message", "Invalid or expired OTP.");
            return ResponseEntity.badRequest().body(res);
        }
    }
    // ==================== SETTINGS & DOCTORS ====================

    @GetMapping("/settings")
    public HospitalSettings getSettings() {
        return settings;
    }

    @PutMapping("/settings")
    public synchronized HospitalSettings updateSettings(@RequestBody HospitalSettings updated) {
        if (updated.getHospitalName() != null) settings.setHospitalName(updated.getHospitalName());
        if (updated.getTagline() != null) settings.setTagline(updated.getTagline());
        if (updated.getAddress() != null) settings.setAddress(updated.getAddress());
        if (updated.getHelpline() != null) settings.setHelpline(updated.getHelpline());
        if (updated.getAvgConsultMins() > 0) settings.setAvgConsultMins(updated.getAvgConsultMins());
        return settings;
    }

    @GetMapping("/doctors")
    public List<Doctor> getDoctors() {
        return doctors;
    }

    @PostMapping("/doctors")
    public Doctor addDoctor(@RequestBody Doctor doc) {
        doc.setId(docIdGenerator.getAndIncrement());
        doc.setAvailable(true);
        doctors.add(doc);
        return doc;
    }

    @PutMapping("/doctors/{id}/toggle")
    public ResponseEntity<Doctor> toggleDoctor(@PathVariable int id) {
        for (Doctor d : doctors) {
            if (d.getId() == id) {
                d.setAvailable(!d.isAvailable());
                return ResponseEntity.ok(d);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable int id) {
        boolean removed = doctors.removeIf(d -> d.getId() == id);
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ==================== TOKEN QUEUE & NOTIFICATIONS ====================

    @GetMapping("/tokens")
    public List<Token> getAllTokens() {
        synchronized (tokenQueue) {
            return tokenQueue.stream()
                    .sorted(Comparator
                            .comparingInt((Token t) -> getPriorityWeight(t.getPriority()))
                            .thenComparingInt(Token::getId))
                    .collect(Collectors.toList());
        }
    }

    @PostMapping("/tokens")
    public Token addToken(@RequestBody Token req) {
        String dept = (req.getDepartment() != null && !req.getDepartment().trim().isEmpty())
                ? req.getDepartment().trim()
                : "General";
        String cleanDept = dept.replaceAll("[^A-Za-z]", "");
        String prefix = cleanDept.length() >= 3 ? cleanDept.substring(0, 3).toUpperCase() : "OPD";

        deptCounters.putIfAbsent(prefix, new AtomicInteger(100));
        int seq = deptCounters.get(prefix).incrementAndGet();

        req.setId(idGenerator.getAndIncrement());
        req.setTokenCode(prefix + "-" + seq);
        req.setStatus("WAITING");
        req.setIssuedTime(LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));

        synchronized (tokenQueue) {
            tokenQueue.add(req);
        }

        String recipient = (req.getPhone() != null && !req.getPhone().trim().isEmpty())
                ? req.getPhone().trim()
                : req.getEmail();
        if (recipient != null && !recipient.trim().isEmpty()) {
            logNotification("SMS & EMAIL", recipient,
                    "Token " + req.getTokenCode() + " confirmed for " + req.getPatientName() +
                    " with " + req.getDoctorName() + " (" + req.getRoomNumber() + ").");
        }
        return req;
    }

    @PutMapping("/tokens/{id}/status")
    public ResponseEntity<Token> updateStatus(@PathVariable int id, @RequestParam String status) {
        synchronized (tokenQueue) {
            Token target = tokenQueue.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
            if (target == null) {
                return ResponseEntity.notFound().build();
            }

            if ("IN_PROGRESS".equalsIgnoreCase(status)) {
                for (Token t : tokenQueue) {
                    if ("IN_PROGRESS".equalsIgnoreCase(t.getStatus()) &&
                        Objects.equals(t.getDoctorName(), target.getDoctorName())) {
                        t.setStatus("COMPLETED");
                    }
                }
                String recipient = (target.getPhone() != null && !target.getPhone().trim().isEmpty())
                        ? target.getPhone().trim()
                        : target.getEmail();
                if (recipient != null && !recipient.trim().isEmpty()) {
                    logNotification("CALL ALERT", recipient,
                            "NOW SERVING: Token " + target.getTokenCode() + " (" + target.getPatientName() +
                            "), please proceed to " + target.getRoomNumber() + ".");
                }
            }
            target.setStatus(status.toUpperCase());
            return ResponseEntity.ok(target);
        }
    }

    @DeleteMapping("/tokens/{id}")
    public ResponseEntity<Void> removeToken(@PathVariable int id) {
        synchronized (tokenQueue) {
            boolean removed = tokenQueue.removeIf(t -> t.getId() == id);
            return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/tokens/clear-completed")
    public ResponseEntity<Void> clearCompleted() {
        synchronized (tokenQueue) {
            tokenQueue.removeIf(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()));
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/notifications")
    public List<NotificationLog> getNotifications() {
        return notifications;
    }

    private void logNotification(String channel, String recipient, String message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
        notifications.add(0, new NotificationLog(channel, recipient, message, time));
        if (notifications.size() > 50) {
            notifications.remove(notifications.size() - 1);
        }
    }

    private int getPriorityWeight(String priority) {
        if ("EMERGENCY".equalsIgnoreCase(priority)) return 1;
        if ("SENIOR".equalsIgnoreCase(priority)) return 2;
        return 3;
    }
    // ==================== DATA MODELS ====================

    public static class UserAccount {
        private String fullName;
        private String email;
        private String phone;
        private String password;
        private String role;

        public UserAccount() {}
        public UserAccount(String fullName, String email, String phone, String password, String role) {
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.password = password;
            this.role = role;
        }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    public static class HospitalSettings {
        private String hospitalName;
        private String tagline;
        private String address;
        private String helpline;
        private int avgConsultMins;

        public HospitalSettings() {}
        public HospitalSettings(String hospitalName, String tagline, String address, String helpline, int avgConsultMins) {
            this.hospitalName = hospitalName;
            this.tagline = tagline;
            this.address = address;
            this.helpline = helpline;
            this.avgConsultMins = avgConsultMins;
        }
        public String getHospitalName() { return hospitalName; }
        public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
        public String getTagline() { return tagline; }
        public void setTagline(String tagline) { this.tagline = tagline; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getHelpline() { return helpline; }
        public void setHelpline(String helpline) { this.helpline = helpline; }
        public int getAvgConsultMins() { return avgConsultMins; }
        public void setAvgConsultMins(int avgConsultMins) { this.avgConsultMins = avgConsultMins; }
    }

    public static class Doctor {
        private int id;
        private String name;
        private String department;
        private String roomNumber;
        private boolean available;

        public Doctor() {}
        public Doctor(int id, String name, String department, String roomNumber, boolean available) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.roomNumber = roomNumber;
            this.available = available;
        }
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
    }

    public static class Token {
        private int id;
        private String tokenCode;
        private String patientName;
        private int age;
        private String gender;
        private String phone;
        private String email;
        private String department;
        private String doctorName;
        private String roomNumber;
        private String priority;
        private String status;
        private String issuedTime;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTokenCode() { return tokenCode; }
        public void setTokenCode(String tokenCode) { this.tokenCode = tokenCode; }
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public String getDoctorName() { return doctorName; }
        public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getIssuedTime() { return issuedTime; }
        public void setIssuedTime(String issuedTime) { this.issuedTime = issuedTime; }
    }

    public static class NotificationLog {
        private String channel;
        private String recipient;
        private String message;
        private String timestamp;

        public NotificationLog(String channel, String recipient, String message, String timestamp) {
            this.channel = channel;
            this.recipient = recipient;
            this.message = message;
            this.timestamp = timestamp;
        }
        public String getChannel() { return channel; }
        public String getRecipient() { return recipient; }
        public String getMessage() { return message; }
        public String getTimestamp() { return timestamp; }
    }
}
