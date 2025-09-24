package com.example.queue.util;

import com.example.queue.core.Task;
import com.example.queue.core.TaskResult;

import java.util.Random;

public class DemoTasks {
    public static Task quickPrint(String msg) {
        return () -> {
            System.out.println("Task: " + msg);
            return TaskResult.SUCCESS;
        };
    }

    public static Task flakyTask(String name) {
        Random rnd = new Random();
        return () -> {
            if (rnd.nextDouble() < 0.6) {
                System.out.println("Flaky " + name + " says: please retry");
                return TaskResult.RETRY;
            }
            System.out.println("Flaky " + name + " succeeded!");
            return TaskResult.SUCCESS;
        };
    }

    public static Task failFast(String name) {
        return () -> {
            System.out.println("Fail-fast " + name + " fails");
            return TaskResult.FAIL;
        };
    }
}