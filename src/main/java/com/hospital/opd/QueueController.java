package com.hospital.opd;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api")
public class QueueController {

    private final List<Map<String, Object>> hospitals = new CopyOnWriteArrayList<>();
    private final Map<String, List<Map<String, Object>>> hospitalQueues = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> tokenCounters = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> completedCounters = new ConcurrentHashMap<>();

    public QueueController() {
        addDefaultHospital("HOSP1", "Manipal OPD Center", "Bengaluru", "DOC2026", "General Medicine,Pediatrics,Orthopedics,Cardiology");
        addDefaultHospital("HOSP2", "Apollo Care Clinic", "Mysuru", "APOLLO26", "General Medicine,Dermatology,ENT,Dental");
        addDefaultHospital("HOSP3", "City Multispecialty OPD", "Hubli", "CITY2026", "General Medicine,Gynecology,Neurology");
    }

    private void addDefaultHospital(String id, String name, String city, String pin, String depts) {
        Map<String, Object> h = new HashMap<>();
        h.put("id", id);
        h.put("name", name);
        h.put("city", city);
        h.put("pin", pin);
        h.put("depts", depts);
        hospitals.add(h);
        hospitalQueues.put(id, new CopyOnWriteArrayList<>());
        tokenCounters.put(id, new AtomicInteger(101));
        completedCounters.put(id, new AtomicInteger(0));
    }

    @GetMapping("/hospitals")
    public List<Map<String, Object>> getHospitals() {
        return hospitals;
    }

    @PostMapping("/hospitals/add")
    public Map<String, Object> addHospital(@RequestBody Map<String, Object> req) {
        String id = "HOSP" + (hospitals.size() + 1);
        req.put("id", id);
        hospitals.add(req);
        hospitalQueues.put(id, new CopyOnWriteArrayList<>());
        tokenCounters.put(id, new AtomicInteger(101));
        completedCounters.put(id, new AtomicInteger(0));
        return req;
    }

    @GetMapping("/queue/{hospitalId}")
    public Map<String, Object> getQueue(@PathVariable String hospitalId) {
        Map<String, Object> res = new HashMap<>();
        res.put("queue", hospitalQueues.getOrDefault(hospitalId, Collections.emptyList()));
        res.put("completed", completedCounters.getOrDefault(hospitalId, new AtomicInteger(0)).get());
        return res;
    }

    @PostMapping("/queue/{hospitalId}/book")
    public Map<String, Object> book(@PathVariable String hospitalId, @RequestBody Map<String, Object> booking) {
        hospitalQueues.putIfAbsent(hospitalId, new CopyOnWriteArrayList<>());
        tokenCounters.putIfAbsent(hospitalId, new AtomicInteger(101));
        int token = tokenCounters.get(hospitalId).getAndIncrement();
        booking.put("token", token);
        booking.put("status", "Waiting");
        hospitalQueues.get(hospitalId).add(booking);
        return booking;
    }

    @PostMapping("/queue/{hospitalId}/call/{token}")
    public void callPatient(@PathVariable String hospitalId, @PathVariable int token) {
        List<Map<String, Object>> list = hospitalQueues.get(hospitalId);
        if (list == null) return;
        for (Map<String, Object> p : list) {
            int t = Integer.parseInt(p.get("token").toString());
            if (t == token) {
                p.put("status", "CALLING");
            } else if ("CALLING".equals(p.get("status"))) {
                p.put("status", "Waiting");
            }
        }
    }

    @DeleteMapping("/queue/{hospitalId}/complete/{token}")
    public void completePatient(@PathVariable String hospitalId, @PathVariable int token) {
        List<Map<String, Object>> list = hospitalQueues.get(hospitalId);
        if (list == null) return;
        boolean removed = list.removeIf(p -> Integer.parseInt(p.get("token").toString()) == token);
        if (removed) {
            completedCounters.computeIfAbsent(hospitalId, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }
}
