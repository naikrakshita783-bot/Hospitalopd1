package com.example.opd; // <-- Replace with your exact package line from OpdApplication.java

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final List<Map<String, Object>> liveQueue = new CopyOnWriteArrayList<>();
    private final AtomicInteger tokenCounter = new AtomicInteger(101);
    private final AtomicInteger completedCounter = new AtomicInteger(0);

    @GetMapping
    public Map<String, Object> getQueue() {
        Map<String, Object> res = new HashMap<>();
        res.put("queue", liveQueue);
        res.put("completed", completedCounter.get());
        return res;
    }

    @PostMapping("/book")
    public Map<String, Object> book(@RequestBody Map<String, Object> booking) {
        int token = tokenCounter.getAndIncrement();
        booking.put("token", token);
        booking.put("status", "Waiting");
        liveQueue.add(booking);
        return booking;
    }

    @PostMapping("/call/{token}")
    public void callPatient(@PathVariable int token) {
        for (Map<String, Object> p : liveQueue) {
            int t = Integer.parseInt(p.get("token").toString());
            if (t == token) {
                p.put("status", "CALLING");
            } else if ("CALLING".equals(p.get("status"))) {
                p.put("status", "Waiting");
            }
        }
    }

    @DeleteMapping("/complete/{token}")
    public void completePatient(@PathVariable int token) {
        boolean removed = liveQueue.removeIf(p -> Integer.parseInt(p.get("token").toString()) == token);
        if (removed) {
            completedCounter.incrementAndGet();
        }
    }
}
