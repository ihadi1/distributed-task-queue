package com.example.queue.core;

@FunctionalInterface
public interface Task {
    TaskResult execute() throws Exception;
}