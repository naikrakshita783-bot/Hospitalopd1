package com.hospital.opd;

import jakarta.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@SpringBootApplication
@EntityScan(basePackageClasses = OpdApplication.class)
@EnableJpaRepositories(basePackageClasses = OpdApplication.class, considerNestedRepositories = true)
public class OpdApplication {

    public static void main(String[] args) {
        String port = System.getenv("PORT");
        System.setProperty("server.port", port != null ? port : "8080");
        System.setProperty("spring.datasource.url", "jdbc:h2:file:./opddata;DB_CLOSE_DELAY=-1");
        System.setProperty("spring.datasource.driverClassName", "org.h2.Driver");
        System.setProperty("spring.datasource.username", "sa");
        System.setProperty("spring.datasource.password", "");
        System.setProperty("spring.jpa.hibernate.ddl-auto", "update");
        SpringApplication.run(OpdApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(HospitalRepo hospitalRepo, UserRepo userRepo, DoctorRepo doctorRepo) {
        return args -> {
            if (userRepo.count() == 0) {
                userRepo.save(new AppUser("Rakshita (Super Admin)", "rakshita@opd.com", "9999999999", "Admin@1234", "SUPER_ADMIN", null));

                Hospital h1 = hospitalRepo.save(new Hospital("City Care Multispeciality Hospital", "MG Road, Karwar", "08382-220100"));
                userRepo.save(new AppUser("City Care Admin", "admin@cityhospital.com", "9876543210", "Hospital@123", "HOSPITAL_ADMIN", h1.getId()));
                doctorRepo.save(new Doctor("Dr. Rajesh Rao", "General Medicine", "09:00 AM - 01:00 PM", "Rs. 300", true, h1.getId(), h1.getName()));
                doctorRepo.save(new Doctor("Dr. Priya Nair", "Pediatrics", "10:00 AM - 02:00 PM", "Rs. 400", true, h1.getId(), h1.getName()));

                Hospital h2 = hospitalRepo.save(new Hospital("Coastal Heart & Ortho Center", "Station Road, Hubli", "0836-2350200"));
                userRepo.save(new AppUser("Coastal Admin", "admin@coastal.com", "9876500001", "Hospital@123", "HOSPITAL_ADMIN", h2.getId()));
                doctorRepo.save(new Doctor("Dr. Vikram Hegde", "Cardiology", "11:00 AM - 04:00 PM", "Rs. 600", true, h2.getId(), h2.getName()));
            }
        };
    }

    @Entity
    @Table(name = "app_users")
    public static class AppUser {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;
        @Column(unique = true)
        private String email;
        private String phone;
        private String password;
        private String role;
        private Long hospitalId;

        public AppUser() {}
        public AppUser(String name, String email, String phone, String password, String role, Long hospitalId) {
            this.name = name; this.email = email; this.phone = phone;
            this.password = password; this.role = role; this.hospitalId = hospitalId;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getPassword() { return password; }
        public String getRole() { return role; }
        public Long getHospitalId() { return hospitalId; }
    }

    @Entity
    public static class Hospital {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;
        private String address;
        private String contactPhone;

        public Hospital() {}
        public Hospital(String name, String address, String contactPhone) {
            this.name = name; this.address = address; this.contactPhone = contactPhone;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
        public String getContactPhone() { return contactPhone; }
    }

    @Entity
    public static class Doctor {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;
        private String specialization;
        private String timings;
        private String fee;
        private boolean available;
        private Long hospitalId;
        private String hospitalName;

        public Doctor() {}
        public Doctor(String name, String specialization, String timings, String fee, boolean available, Long hospitalId, String hospitalName) {
            this.name = name; this.specialization = specialization; this.timings = timings;
            this.fee = fee; this.available = available; this.hospitalId = hospitalId; this.hospitalName = hospitalName;
        }
        public Long getId() { return id; }
        public String getName() { return name; }
        public String getSpecialization() { return specialization; }
        public String getTimings() { return timings; }
        public String getFee() { return fee; }
        public boolean isAvailable() { return available; }
        public Long getHospitalId() { return hospitalId; }
        public String getHospitalName() { return hospitalName; }
    }

    @Entity
    public static class AppointmentToken {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private int tokenNumber;
        private String tokenCode;
        private Long patientId;
        private String patientName;
        private String patientPhone;
        private Long hospitalId;
        private String hospitalName;
        private Long doctorId;
        private String doctorName;
        private String specialization;
        private String appointmentDate;
        private String appointmentTime;
        private String status;

        public AppointmentToken() {}
        public Long getId() { return id; }
        public int getTokenNumber() { return tokenNumber; }
        public void setTokenNumber(int tokenNumber) { this.tokenNumber = tokenNumber; }
        public String getTokenCode() { return tokenCode; }
        public void setTokenCode(String tokenCode) { this.tokenCode = tokenCode; }
        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public String getPatientPhone() { return patientPhone; }
        public void setPatientPhone(String patientPhone) { this.patientPhone = patientPhone; }
        public Long getHospitalId() { return hospitalId; }
        public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
        public String getHospitalName() { return hospitalName; }
        public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
        public Long getDoctorId() { return doctorId; }
        public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
        public String getDoctorName() { return doctorName; }
        public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
        public String getSpecialization() { return specialization; }
        public void setSpecialization(String specialization) { this.specialization = specialization; }
        public String getAppointmentDate() { return appointmentDate; }
        public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }
        public String getAppointmentTime() { return appointmentTime; }
        public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
    public interface UserRepo extends JpaRepository<AppUser, Long> {
        Optional<AppUser> findByEmailIgnoreCase(String email);
    }
    public interface HospitalRepo extends JpaRepository<Hospital, Long> {}
    public interface DoctorRepo extends JpaRepository<Doctor, Long> {
        List<Doctor> findByHospitalId(Long hospitalId);
    }
    public interface TokenRepo extends JpaRepository<AppointmentToken, Long> {
        List<AppointmentToken> findByPatientIdOrderByIdDesc(Long patientId);
        List<AppointmentToken> findByHospitalIdOrderByAppointmentDateAscTokenNumberAsc(Long hospitalId);
        List<AppointmentToken> findByDoctorIdAndAppointmentDate(Long doctorId, String appointmentDate);
    }

    @RestController
    @RequestMapping("/api")
    @CrossOrigin(origins = "*")
    public static class ApiController {
        private final UserRepo userRepo;
        private final HospitalRepo hospitalRepo;
        private final DoctorRepo doctorRepo;
        private final TokenRepo tokenRepo;

        public ApiController(UserRepo userRepo, HospitalRepo hospitalRepo, DoctorRepo doctorRepo, TokenRepo tokenRepo) {
            this.userRepo = userRepo; this.hospitalRepo = hospitalRepo;
            this.doctorRepo = doctorRepo; this.tokenRepo = tokenRepo;
        }

        private void cleanupExpiredTokens() {
            ZoneId istZone = ZoneId.of("Asia/Kolkata");
            LocalDateTime nowIst = LocalDateTime.now(istZone);
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

            List<AppointmentToken> all = tokenRepo.findAll();
            for (AppointmentToken t : all) {
                try {
                    LocalDate date = LocalDate.parse(t.getAppointmentDate());
                    LocalTime time = LocalTime.parse(t.getAppointmentTime().toUpperCase(), timeFmt);
                    LocalDateTime slotEnd = LocalDateTime.of(date, time).plusMinutes(30);
                    if (nowIst.isAfter(slotEnd)) {
                        tokenRepo.delete(t);
                    }
                } catch (Exception ignored) {}
            }
        }

        private boolean isStrongPassword(String pwd) {
            if (pwd == null || pwd.length() < 8) return false;
            boolean hasUpper = pwd.chars().anyMatch(Character::isUpperCase);
            boolean hasLower = pwd.chars().anyMatch(Character::isLowerCase);
            boolean hasDigit = pwd.chars().anyMatch(Character::isDigit);
            return hasUpper && hasLower && hasDigit;
        }

        @PostMapping("/auth/signup-patient")
        public ResponseEntity<?> signupPatient(@RequestBody Map<String, String> req) {
            String email = req.get("email") != null ? req.get("email").trim().toLowerCase() : "";
            String phone = req.get("phone") != null ? req.get("phone").trim() : "";
            String password = req.get("password");

            if (email.isEmpty() || phone.length() < 10) {
                return ResponseEntity.badRequest().body(Map.of("error", "Valid email and 10-digit mobile number are required."));
            }
            if (!isStrongPassword(password)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Weak password! Use 8+ characters with uppercase, lowercase, and a number."));
            }
            if (userRepo.findByEmailIgnoreCase(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already registered! Please go to the Login tab."));
            }

            AppUser user = new AppUser(req.get("name").trim(), email, phone, password, "PATIENT", null);
            userRepo.save(user);
            return ResponseEntity.ok(sanitizeUser(user));
        }

        @PostMapping("/auth/login")
        public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
            String email = req.get("email") != null ? req.get("email").trim().toLowerCase() : "";
            Optional<AppUser> opt = userRepo.findByEmailIgnoreCase(email);
            if (opt.isEmpty() || !opt.get().getPassword().equals(req.get("password"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid email or password."));
            }
            return ResponseEntity.ok(sanitizeUser(opt.get()));
        }

        @PostMapping("/superadmin/{adminId}/hospitals")
        public ResponseEntity<?> createHospitalBySuperAdmin(@PathVariable Long adminId, @RequestBody Map<String, String> req) {
            Optional<AppUser> superAdmin = userRepo.findById(adminId);
            if (superAdmin.isEmpty() || !"SUPER_ADMIN".equals(superAdmin.get().getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access Denied: Only Super Admin can add hospitals."));
            }
            String email = req.get("email").trim().toLowerCase();
            if (userRepo.findByEmailIgnoreCase(email).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Admin email already exists."));
            }
            Hospital hospital = hospitalRepo.save(new Hospital(req.get("hospitalName"), req.get("address"), req.get("phone")));
            AppUser hospitalAdmin = new AppUser(req.get("adminName"), email, req.get("phone"), req.get("password"), "HOSPITAL_ADMIN", hospital.getId());
            userRepo.save(hospitalAdmin);
            return ResponseEntity.ok(hospital);
        }

        @GetMapping("/hospitals")
        public List<Hospital> getHospitals() { return hospitalRepo.findAll(); }

        @GetMapping("/doctors")
        public List<Doctor> getAllDoctors() { return doctorRepo.findAll(); }

        @PostMapping("/hospital/{hospitalId}/doctors")
        public ResponseEntity<?> addDoctor(@PathVariable Long hospitalId, @RequestBody Map<String, String> req) {
            Hospital h = hospitalRepo.findById(hospitalId).orElseThrow();
            Doctor doc = new Doctor(req.get("name"), req.get("specialization"), req.get("timings"), req.get("fee"), true, hospitalId, h.getName());
            return ResponseEntity.ok(doctorRepo.save(doc));
        }

        @PostMapping("/tokens/book")
        public ResponseEntity<?> bookToken(@RequestBody Map<String, Object> req) {
            cleanupExpiredTokens();
            Long patientId = Long.valueOf(req.get("patientId").toString());
            Long doctorId = Long.valueOf(req.get("doctorId").toString());
            String date = req.get("appointmentDate").toString();
            String time = req.get("appointmentTime").toString();

            AppUser patient = userRepo.findById(patientId).orElseThrow();
            Doctor doc = doctorRepo.findById(doctorId).orElseThrow();

            List<AppointmentToken> existing = tokenRepo.findByDoctorIdAndAppointmentDate(doctorId, date);
            int nextNum = existing.stream().mapToInt(AppointmentToken::getTokenNumber).max().orElse(0) + 1;
            String prefix = doc.getSpecialization().substring(0, Math.min(3, doc.getSpecialization().length())).toUpperCase();

            AppointmentToken token = new AppointmentToken();
            token.setTokenNumber(nextNum);
            token.setTokenCode(prefix + "-" + String.format("%02d", nextNum));
            token.setPatientId(patient.getId());
            token.setPatientName(patient.getName());
            token.setPatientPhone(patient.getPhone());
            token.setHospitalId(doc.getHospitalId());
            token.setHospitalName(doc.getHospitalName());
            token.setDoctorId(doc.getId());
            token.setDoctorName(doc.getName());
            token.setSpecialization(doc.getSpecialization());
            token.setAppointmentDate(date);
            token.setAppointmentTime(time);
            token.setStatus("BOOKED");

            return ResponseEntity.ok(tokenRepo.save(token));
        }

        @GetMapping("/tokens/patient/{patientId}")
        public List<AppointmentToken> getPatientTokens(@PathVariable Long patientId) {
            cleanupExpiredTokens();
            return tokenRepo.findByPatientIdOrderByIdDesc(patientId);
        }

        @DeleteMapping("/tokens/{tokenId}/patient/{patientId}")
        public ResponseEntity<?> deleteOwnToken(@PathVariable Long tokenId, @PathVariable Long patientId) {
            Optional<AppointmentToken> opt = tokenRepo.findById(tokenId);
            if (opt.isEmpty()) return ResponseEntity.notFound().build();
            if (!opt.get().getPatientId().equals(patientId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access Denied."));
            }
            tokenRepo.delete(opt.get());
            return ResponseEntity.ok(Map.of("deleted", true));
        }

        @GetMapping("/tokens/hospital/{hospitalId}")
        public List<AppointmentToken> getHospitalTokens(@PathVariable Long hospitalId) {
            cleanupExpiredTokens();
            return tokenRepo.findByHospitalIdOrderByAppointmentDateAscTokenNumberAsc(hospitalId);
        }

        @PutMapping("/tokens/{tokenId}/hospital/{hospitalId}/status")
        public ResponseEntity<?> updateTokenStatus(@PathVariable Long tokenId, @PathVariable Long hospitalId, @RequestBody Map<String, String> req) {
            AppointmentToken token = tokenRepo.findById(tokenId).orElseThrow();
            if (!token.getHospitalId().equals(hospitalId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            token.setStatus(req.get("status"));
            return ResponseEntity.ok(tokenRepo.save(token));
     
        }
            private Map<String, Object> sanitizeUser(AppUser u) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("name", u.getName());
            map.put("email", u.getEmail());
            map.put("phone", u.getPhone());
            map.put("role", u.getRole());
            map.put("hospitalId", u.getHospitalId());
            return map;
        }
    }
}

