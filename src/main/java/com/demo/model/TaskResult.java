package com.demo.model;

public class TaskResult {

    private int taskId;
    private String threadName;
    private long durationMs;
    private String status;
    private String result;

    public TaskResult() {}

    public TaskResult(int taskId, String threadName, long durationMs, String status, String result) {
        this.taskId = taskId;
        this.threadName = threadName;
        this.durationMs = durationMs;
        this.status = status;
        this.result = result;
    }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public String getThreadName() { return threadName; }
    public void setThreadName(String threadName) { this.threadName = threadName; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
}
