package com.example.queue.core;

import java.util.concurrent.DelayQueue;

public class InMemoryJobQueue implements JobQueue {
    private final DelayQueue<Job> queue = new DelayQueue<>();

    @Override
    public void enqueue(Task task) {
        queue.put(new Job(task));
    }

    @Override
    public Job take() throws InterruptedException {
        return queue.take();
    }

    @Override
    public void requeue(Job job, long delayMs) {
        job.incrementAttempts();
        job.scheduleIn(delayMs);
        queue.put(job);
    }

    @Override
    public int size() {
        return queue.size();
    }
}