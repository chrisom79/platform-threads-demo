package com.demo.controller;

import com.demo.model.BenchmarkResult;
import com.demo.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TaskController {

    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Endpoint principal: ejecuta N tareas I/O-bound con Platform Threads.
     *
     * Prueba el problema:
     *   curl "http://localhost:8080/api/tasks?count=10"   <- ok, cabe en el pool
     *   curl "http://localhost:8080/api/tasks?count=30"   <- las 20 extra esperan en cola
     *   curl "http://localhost:8080/api/tasks?count=100"  <- tiempo muy alto, threads esperan
     */
    @GetMapping("/tasks")
    public ResponseEntity<BenchmarkResult> runTasks(
            @RequestParam(defaultValue = "10") int count) {

        log.info("Request recibido: {} tareas con Platform Threads", count);

        if (count < 1 || count > 200) {
            return ResponseEntity.badRequest().build();
        }

        BenchmarkResult result = taskService.runTasks(count);
        return ResponseEntity.ok(result);
    }

    /**
     * Muestra el estado actual de los threads de la JVM.
     * Util para ver cuantos threads estan vivos y cuantos bloqueados.
     *
     *   curl http://localhost:8080/api/threads/info
     */
    @GetMapping("/threads/info")
    public ResponseEntity<Map<String, Object>> getThreadInfo() {
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

        Map<String, Object> info = new HashMap<>();
        info.put("threadCount", threadBean.getThreadCount());
        info.put("peakThreadCount", threadBean.getPeakThreadCount());
        info.put("daemonThreadCount", threadBean.getDaemonThreadCount());
        info.put("totalStartedThreadCount", threadBean.getTotalStartedThreadCount());
        info.put("blockedThreads", countBlockedThreads(threadBean));
        info.put("waitingThreads", countWaitingThreads(threadBean));
        info.put("runnableThreads", countRunnableThreads(threadBean));
        info.put("note", "Con Platform Threads, cada thread bloqueado en I/O ocupa ~1MB de stack");

        return ResponseEntity.ok(info);
    }

    /**
     * Endpoint de health simple.
     *
     *   curl http://localhost:8080/api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("mode", "PLATFORM_THREADS");
        response.put("warning", "Este modo tiene problemas de performance bajo alta concurrencia");
        return ResponseEntity.ok(response);
    }

    private long countBlockedThreads(ThreadMXBean bean) {
        long count = 0;
        for (long id : bean.getAllThreadIds()) {
            Thread.State state = bean.getThreadInfo(id).getThreadState();
            if (state == Thread.State.BLOCKED) count++;
        }
        return count;
    }

    private long countWaitingThreads(ThreadMXBean bean) {
        long count = 0;
        for (long id : bean.getAllThreadIds()) {
            Thread.State state = bean.getThreadInfo(id).getThreadState();
            if (state == Thread.State.WAITING || state == Thread.State.TIMED_WAITING) count++;
        }
        return count;
    }

    private long countRunnableThreads(ThreadMXBean bean) {
        long count = 0;
        for (long id : bean.getAllThreadIds()) {
            Thread.State state = bean.getThreadInfo(id).getThreadState();
            if (state == Thread.State.RUNNABLE) count++;
        }
        return count;
    }
}
