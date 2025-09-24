package com.example.queue.core;

public class Worker implements Runnable {
    private final JobQueue queue;
    private final int maxRetries;
    private final String name;
    private final long backoffBaseMs;

    public Worker(String name, JobQueue queue, int maxRetries, long backoffBaseMs) {
        this.name = name;
        this.queue = queue;
        this.maxRetries = maxRetries;
        this.backoffBaseMs = backoffBaseMs;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            Job job;
            try {
                job = queue.take(); // blocks until ready
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }

            try {
                System.out.printf("[%s] Picked job %s (attempt %d)%n",
                        name, job.getId(), job.getAttempts() + 1);

                TaskResult result = job.getTask().execute();

                switch (result) {
                    case SUCCESS -> {
                        onSuccess(job);
                        System.out.printf("[%s] Job %s SUCCESS%n", name, job.getId());
                    }
                    case RETRY -> handleRetry(job);
                    case FAIL -> {
                        onFailFinal(job);
                        System.out.printf("[%s] Job %s FAIL (non-retryable)%n", name, job.getId());
                    }
                }
            } catch (Exception ex) {
                System.out.printf("[%s] Exception on job %s: %s%n", name, job.getId(), ex.getMessage());
                handleRetry(job);
            }
        }
    }

    private void handleRetry(Job job) {
        if (job.getAttempts() < maxRetries) {
            long backoff = backoffMillis(job.getAttempts());
            System.out.printf("[%s] Job %s RETRY in %d ms%n", name, job.getId(), backoff);
            queue.requeue(job, backoff);
        } else {
            onFailFinal(job);
            System.out.printf("[%s] Job %s FAILED after %d attempts%n",
                    name, job.getId(), job.getAttempts() + 1);
        }
    }

    private long backoffMillis(int attemptsSoFar) {
        return (long) (backoffBaseMs * Math.pow(2, Math.max(0, attemptsSoFar)));
    }


    protected void onSuccess(Job job) {}
    protected void onFailFinal(Job job) {}
}