package com.example.queue;

import com.example.queue.core.InMemoryJobQueue;
import com.example.queue.core.JobQueue;
import com.example.queue.core.Worker;
import com.example.queue.util.DemoTasks;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        JobQueue queue = new InMemoryJobQueue();

        // start workers
        Thread w1 = new Thread(new Worker("worker-1", queue, 3, 500));
        Thread w2 = new Thread(new Worker("worker-2", queue, 3,500));
        w1.start();
        w2.start();

        // enqueue tasks
        queue.enqueue(DemoTasks.quickPrint("hello world"));
        queue.enqueue(DemoTasks.failFast("X"));
        queue.enqueue(DemoTasks.flakyTask("Y"));

        for (int i = 0; i < 10; i++) {
            queue.enqueue(DemoTasks.quickPrint("msg-" + i));
        }

        Thread.sleep(5000);
        w1.interrupt();
        w2.interrupt();
        w1.join();
        w2.join();
        System.out.println("Done.");
    }
}