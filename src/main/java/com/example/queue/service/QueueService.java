package com.example.queue.service;

import com.example.queue.core.InMemoryJobQueue;
import com.example.queue.core.JobQueue;
import com.example.queue.core.Task;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class QueueService {
    private final JobQueue jobQueue = new InMemoryJobQueue();
    private final AtomicLong processed = new AtomicLong();
    private final AtomicLong failed = new AtomicLong();

    public JobQueue getQueue() { return jobQueue; }

    public void enqueue(Task task) { jobQueue.enqueue(task); }

    public void incProcessed() { processed.incrementAndGet(); }
    public void incFailed() { failed.incrementAndGet(); }

    public Map<String, Object> stats() {
        return Map.of(
                "queueDepth", jobQueue.size(),
                "processed", processed.get(),
                "failed", failed.get()
        );
    }
}