package com.demo.service;

import com.demo.model.BenchmarkResult;
import com.demo.model.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final ExecutorService executor;
    private final ExternalServiceSimulator simulator;

    public TaskService(@Qualifier("taskExecutor") ExecutorService executor,
                       ExternalServiceSimulator simulator) {
        this.executor = executor;
        this.simulator = simulator;
    }

    // PROBLEMA PRINCIPAL: ejecutar N tareas con Platform Threads
    // Con pool de 10 y 50 tareas, las primeras 10 empiezan,
    // las otras 40 esperan en la queue hasta que se libere un thread
    public BenchmarkResult runTasks(int taskCount) {
        log.info("=== Iniciando {} tareas con Platform Threads (pool fijo de 10) ===", taskCount);
        log.warn("Si taskCount > 10, las tareas extra ESPERAN en cola hasta que un thread se libere");

        long startTime = System.currentTimeMillis();
        List<Future<TaskResult>> futures = new ArrayList<>();

        // Enviar todas las tareas al pool
        for (int i = 1; i <= taskCount; i++) {
            final int taskId = i;
            Future<TaskResult> future = executor.submit(() -> executeTask(taskId));
            futures.add(future);
        }

        log.info("Todas las tareas enviadas al pool. Esperando resultados...");
        log.info("Threads activos ahora: {}", Thread.activeCount());

        // Recolectar resultados
        List<TaskResult> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (Future<TaskResult> future : futures) {
            try {
                TaskResult result = future.get();  // espera bloqueante
                results.add(result);
                if ("SUCCESS".equals(result.getStatus())) {
                    successCount++;
                } else {
                    failureCount++;
                }
            } catch (InterruptedException | ExecutionException e) {
                log.error("Error obteniendo resultado de tarea", e);
                failureCount++;
            }
        }

        long totalDuration = System.currentTimeMillis() - startTime;

        BenchmarkResult benchmark = new BenchmarkResult();
        benchmark.setMode("PLATFORM_THREADS (fixed pool = 10)");
        benchmark.setTotalTasks(taskCount);
        benchmark.setTotalDurationMs(totalDuration);
        benchmark.setAvgTaskDurationMs(results.stream()
                .mapToLong(TaskResult::getDurationMs)
                .sum() / Math.max(results.size(), 1));
        benchmark.setSuccessCount(successCount);
        benchmark.setFailureCount(failureCount);
        benchmark.setActiveThreadCount(Thread.activeCount());
        benchmark.setTasks(results);

        log.info("=== Completadas {} tareas en {} ms ===", taskCount, totalDuration);
        return benchmark;
    }

    private TaskResult executeTask(int taskId) {
        long taskStart = System.currentTimeMillis();
        String threadName = Thread.currentThread().getName();

        log.debug("Task {} - iniciada en '{}'", taskId, threadName);

        try {
            // Paso 1: Llamada I/O bloqueante (simula API externa)
            // El thread queda BLOQUEADO aqui, ocupando 1MB de stack sin hacer nada
            String apiResult = simulator.callExternalApi(taskId, 500);

            // Paso 2: Query a DB (otro bloqueo)
            String dbResult = simulator.callDatabaseQuery(taskId);

            // Paso 3: CPU work en el mismo thread
            // Mezclar I/O y CPU work en el mismo thread es otro anti-pattern
            long computation = simulator.complexComputation(1);

            long duration = System.currentTimeMillis() - taskStart;

            return new TaskResult(
                    taskId,
                    threadName,
                    duration,
                    "SUCCESS",
                    apiResult + " | " + dbResult + " | computed=" + computation
            );

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - taskStart;
            log.error("Task {} FALLO en '{}'", taskId, threadName, e);
            return new TaskResult(taskId, threadName, duration, "FAILED", e.getMessage());
        }
    }
}
