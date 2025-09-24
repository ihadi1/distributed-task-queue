package com.example.queue.core;

public interface JobQueue {
    void enqueue(Task task);
    Job take() throws InterruptedException;  // blocks until a job is ready
    void requeue(Job job, long delayMs);
    int size();
}