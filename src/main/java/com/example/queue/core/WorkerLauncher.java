package com.example.queue.core;

import com.example.queue.service.QueueProperties;
import com.example.queue.service.QueueService;
import com.example.queue.util.DemoTasks;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class WorkerLauncher {
    private final QueueService qs;
    private final QueueProperties props;
    private final List<Thread> workers = new ArrayList<>();

    public WorkerLauncher(QueueService qs, QueueProperties props) {
        this.qs = qs;
        this.props = props;
    }

    @PostConstruct
    void start() {
        for (int i = 1; i <= props.getWorkers(); i++) {
            final String name = "worker-" + i;

            Thread t = new Thread(new Worker(name, qs.getQueue(),
                    props.getMaxRetries(), props.getBackoffBaseMs()) {

                @Override
                protected void onSuccess(Job job) { qs.incProcessed(); }

                @Override
                protected void onFailFinal(Job job) { qs.incFailed(); }
            });

            t.start();
            workers.add(t);
        }

        qs.enqueue(DemoTasks.quickPrint("hello from Spring Boot"));
        qs.enqueue(DemoTasks.failFast("boot-demo"));
        qs.enqueue(DemoTasks.flakyTask("boot-flaky"));
    }

    @PreDestroy
    void stop() throws InterruptedException {
        for (Thread t : workers) t.interrupt();
        for (Thread t : workers) t.join();
    }
}