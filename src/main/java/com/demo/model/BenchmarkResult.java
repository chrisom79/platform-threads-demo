package com.demo.model;

import java.util.List;

public class BenchmarkResult {

    private String mode;
    private int totalTasks;
    private long totalDurationMs;
    private long avgTaskDurationMs;
    private int successCount;
    private int failureCount;
    private int activeThreadCount;
    private List<TaskResult> tasks;

    public BenchmarkResult() {}

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public int getTotalTasks() { return totalTasks; }
    public void setTotalTasks(int totalTasks) { this.totalTasks = totalTasks; }

    public long getTotalDurationMs() { return totalDurationMs; }
    public void setTotalDurationMs(long totalDurationMs) { this.totalDurationMs = totalDurationMs; }

    public long getAvgTaskDurationMs() { return avgTaskDurationMs; }
    public void setAvgTaskDurationMs(long avgTaskDurationMs) { this.avgTaskDurationMs = avgTaskDurationMs; }

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getFailureCount() { return failureCount; }
    public void setFailureCount(int failureCount) { this.failureCount = failureCount; }

    public int getActiveThreadCount() { return activeThreadCount; }
    public void setActiveThreadCount(int activeThreadCount) { this.activeThreadCount = activeThreadCount; }

    public List<TaskResult> getTasks() { return tasks; }
    public void setTasks(List<TaskResult> tasks) { this.tasks = tasks; }
}
