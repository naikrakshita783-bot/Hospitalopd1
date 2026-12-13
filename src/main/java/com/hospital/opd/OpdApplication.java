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

import java.util.*;

@SpringBootApplication
@EntityScan(basePackageClasses = OpdApplication.class)
@EnableJpaRepositories(basePackageClasses = OpdApplication.class, considerNestedRepositories = true)
public class OpdApplication {

    public static void main(String[] args) {
        String port = System.getenv("PORT");
        System.setProperty("server.port", port != null ? port : "8080");
        System.setProperty("spring.datasource.url", "jdbc:h2:mem:opddb;DB_CLOSE_DELAY=-1");
        System.setProperty("spring.datasource.driverClassName", "org.h2.Driver");
        System.setProperty("spring.datasource.username", "sa");
        System.setProperty("spring.datasource.password", "");
        System.setProperty("spring.jpa.hibernate.ddl-auto", "update");
        SpringApplication.run(OpdApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(HospitalRepo hospitalRepo, UserRepo userRepo, DoctorRepo doctorRepo) {
        return args -> {
            if (hospitalRepo.count() == 0) {
                Hospital h1 = hospitalRepo.save(new Hospital("City Care Multispeciality Hospital", "MG Road, Karwar", "08382-220100"));
                userRepo.save(new AppUser("City Care Admin", "admin@cityhospital.com", "9876543210", "admin123", "HOSPITAL_ADMIN", h1.getId()));
                doctorRepo.save(new Doctor("Dr. Rajesh Rao", "General Medicine", "09:00 AM - 01:00 PM", "Rs. 300", true, h1.getId(), h1.getName()));
                doctorRepo.save(new Doctor("Dr. Priya Nair", "Pediatrics", "10:00 AM - 02:00 PM", "Rs. 400", true, h1.getId(), h1.getName()));

                Hospital h2 = hospitalRepo.save(new Hospital("Coastal Heart & Ortho Center", "Station Road, Hubli", "0836-2350200"));
                userRepo.save(new AppUser("Coastal Admin", "admin@coastal.com", "9876500001", "admin123", "HOSPITAL_ADMIN", h2.getId()));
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
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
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
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getContactPhone() { return contactPhone; }
        public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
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
        public void setAvailable(boolean available) { this.available = available; }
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
        Optional<AppUser> findByEmail(String email);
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

        @PostMapping("/auth/signup-patient")
        public ResponseEntity<?> signupPatient(@RequestBody Map<String, String> req) {
            if (userRepo.findByEmail(req.get("email")).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
            }
            AppUser user = new AppUser(req.get("name"), req.get("email"), req.get("phone"), req.get("password"), "PATIENT", null);
            userRepo.save(user);
            return ResponseEntity.ok(sanitizeUser(user));
        }

        @PostMapping("/auth/signup-hospital")
        public ResponseEntity<?> signupHospital(@RequestBody Map<String, String> req) {
            if (userRepo.findByEmail(req.get("email")).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
            }
            Hospital hospital = hospitalRepo.save(new Hospital(req.get("hospitalName"), req.get("address"), req.get("phone")));
            AppUser admin = new AppUser(req.get("adminName"), req.get("email"), req.get("phone"), req.get("password"), "HOSPITAL_ADMIN", hospital.getId());
            userRepo.save(admin);
            return ResponseEntity.ok(sanitizeUser(admin));
        }

        @PostMapping("/auth/login")
        public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
            Optional<AppUser> opt = userRepo.findByEmail(req.get("email"));
            if (opt.isEmpty() || !opt.get().getPassword().equals(req.get("password"))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid email or password"));
            }
            return ResponseEntity.ok(sanitizeUser(opt.get()));
        }

        @PutMapping("/patient/{id}/settings")
        public ResponseEntity<?> updatePatient(@PathVariable Long id, @RequestBody Map<String, String> req) {
            Optional<AppUser> opt = userRepo.findById(id);
            if (opt.isEmpty()) return ResponseEntity.notFound().build();
            AppUser u = opt.get();
            u.setName(req.get("name"));
            u.setPhone(req.get("phone"));
            if (req.get("password") != null && !req.get("password").isBlank()) {
                u.setPassword(req.get("password"));
            }
            userRepo.save(u);
            return ResponseEntity.ok(sanitizeUser(u));
        }

        @GetMapping("/hospitals")
        public List<Hospital> getHospitals() { return hospitalRepo.findAll(); }

        @GetMapping("/doctors")
        public List<Doctor> getAllDoctors() { return doctorRepo.findAll(); }

        @GetMapping("/hospital/{hospitalId}")
        public ResponseEntity<Hospital> getHospital(@PathVariable Long hospitalId) {
            return hospitalRepo.findById(hospitalId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        }

        @PutMapping("/hospital/{hospitalId}")
        public ResponseEntity<?> updateHospital(@PathVariable Long hospitalId, @RequestBody Map<String, String> req) {
            Optional<Hospital> opt = hospitalRepo.findById(hospitalId);
            if (opt.isEmpty()) return ResponseEntity.notFound().build();
            Hospital h = opt.get();
            h.setName(req.get("name"));
            h.setAddress(req.get("address"));
            h.setContactPhone(req.get("contactPhone"));
            hospitalRepo.save(h);
            return ResponseEntity.ok(h);
        }

        @PostMapping("/hospital/{hospitalId}/doctors")
        public ResponseEntity<?> addDoctor(@PathVariable Long hospitalId, @RequestBody Map<String, String> req) {
            Hospital h = hospitalRepo.findById(hospitalId).orElseThrow();
            Doctor doc = new Doctor(req.get("name"), req.get("specialization"), req.get("timings"), req.get("fee"), true, hospitalId, h.getName());
            return ResponseEntity.ok(doctorRepo.save(doc));
        }

        @PutMapping("/hospital/{hospitalId}/doctors/{docId}/toggle")
        public ResponseEntity<?> toggleDoctor(@PathVariable Long hospitalId, @PathVariable Long docId) {
            Doctor d = doctorRepo.findById(docId).orElseThrow();
            if (!d.getHospitalId().equals(hospitalId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            d.setAvailable(!d.isAvailable());
            return ResponseEntity.ok(doctorRepo.save(d));
        }

        @DeleteMapping("/hospital/{hospitalId}/doctors/{docId}")
        public ResponseEntity<?> deleteDoctor(@PathVariable Long hospitalId, @PathVariable Long docId) {
            Doctor d = doctorRepo.findById(docId).orElseThrow();
            if (!d.getHospitalId().equals(hospitalId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            doctorRepo.delete(d);
            return ResponseEntity.ok(Map.of("deleted", true));
        }

        @PostMapping("/tokens/book")
        public ResponseEntity<?> bookToken(@RequestBody Map<String, Object> req) {
            Long patientId = Long.valueOf(req.get("patientId").toString());
            Long doctorId = Long.valueOf(req.get("doctorId").toString());
            String date = req.get("appointmentDate").toString();
            String time = req.get("appointmentTime").toString();

            AppUser patient = userRepo.findById(patientId).orElseThrow();
            Doctor doc = doctorRepo.findById(doctorId).orElseThrow();

            if (!doc.isAvailable()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Selected doctor is currently unavailable"));
            }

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
            return tokenRepo.findByPatientIdOrderByIdDesc(patientId);
        }

        @DeleteMapping("/tokens/{tokenId}/patient/{patientId}")
        public ResponseEntity<?> deleteOwnToken(@PathVariable Long tokenId, @PathVariable Long patientId) {
            Optional<AppointmentToken> opt = tokenRepo.findById(tokenId);
            if (opt.isEmpty()) return ResponseEntity.notFound().build();
            AppointmentToken token = opt.get();

            if (!token.getPatientId().equals(patientId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access Denied: You can only delete your own token."));
            }
            tokenRepo.delete(token);
            return ResponseEntity.ok(Map.of("deleted", true));
        }

        @GetMapping("/tokens/hospital/{hospitalId}")
        public List<AppointmentToken> getHospitalTokens(@PathVariable Long hospitalId) {
            return tokenRepo.findByHospitalIdOrderByAppointmentDateAscTokenNumberAsc(hospitalId);
        }

        @PutMapping("/tokens/{tokenId}/hospital/{hospitalId}/status")
        public ResponseEntity<?> updateTokenStatus(@PathVariable Long tokenId, @PathVariable Long hospitalId, @RequestBody Map<String, String> req) {
            AppointmentToken token = tokenRepo.findById(tokenId).orElseThrow();
            if (!token.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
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
