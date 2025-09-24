package com.example.queue.controller;

import com.example.queue.util.DemoTasks;
import com.example.queue.service.QueueService;
import com.example.queue.core.Task;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class QueueController {
    private final QueueService qs;

    public QueueController(QueueService qs) { this.qs = qs; }

    record EnqueueReq(String type, String payload) {}

    @PostMapping("/tasks")
    public Map<String, String> enqueue(@RequestBody EnqueueReq req) {
        Task t = switch (req.type()) {
            case "print" -> DemoTasks.quickPrint(req.payload());
            case "flaky" -> DemoTasks.flakyTask(req.payload());
            case "fail"  -> DemoTasks.failFast(req.payload());
            default -> throw new IllegalArgumentException("unknown type: " + req.type());
        };
        qs.enqueue(t);
        return Map.of("status", "enqueued");
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() { return qs.stats(); }
}