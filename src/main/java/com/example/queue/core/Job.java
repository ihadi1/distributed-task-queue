package com.example.queue.core;

import java.util.UUID;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

public class Job implements Delayed {
private final String id;
private final Task task;
private int attempts;
private long nextRunAtMillis;

public Job(Task task) {
this.id = UUID.randomUUID().toString();
this.task = task;
this.attempts = 0;
this.nextRunAtMillis = System.currentTimeMillis();
}

public String getId() { return id; }
public Task getTask() { return task; }
public int getAttempts() { return attempts; }
public void incrementAttempts() { attempts++; }
public void scheduleIn(long delayMs) { this.nextRunAtMillis = System.currentTimeMillis() + delayMs; }

@Override
public long getDelay(TimeUnit unit) {
long diff = nextRunAtMillis - System.currentTimeMillis();
return unit.convert(diff, TimeUnit.MILLISECONDS);
}

@Override
public int compareTo(Delayed other) {
if (this == other) return 0;
if (other instanceof Job j) {
return Long.compare(this.nextRunAtMillis, j.nextRunAtMillis);
}
long d = getDelay(TimeUnit.MILLISECONDS) - other.getDelay(TimeUnit.MILLISECONDS);
return d == 0 ? 0 : (d < 0 ? -1 : 1);
}
}