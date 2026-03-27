package com.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ExternalServiceSimulator {

    private static final Logger log = LoggerFactory.getLogger(ExternalServiceSimulator.class);

    // PROBLEMA #2: I/O bloqueante - el thread queda ocupado sin hacer nada
    // durante todo el tiempo de espera (simula llamada a DB, API externa, etc.)
    public String callExternalApi(int taskId, int delayMs) {
        String threadName = Thread.currentThread().getName();
        log.debug("Task {} - Thread '{}' BLOQUEADO esperando respuesta externa ({} ms)...",
                taskId, threadName, delayMs);

        try {
            // El thread de plataforma queda BLOQUEADO aqui, consumiendo memoria del stack
            // (~1MB por thread) sin hacer trabajo util
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "ERROR: interrumpido";
        }

        log.debug("Task {} - Thread '{}' LIBERADO despues de {} ms", taskId, threadName, delayMs);
        return "Respuesta de API externa para task-" + taskId;
    }

    // PROBLEMA #3: CPU work mezclado con I/O en el mismo thread
    // No hay separacion de concerns: el mismo thread que espera I/O
    // tambien hace calculo pesado, saturando el pool
    public long complexComputation(int iterations) {
        String threadName = Thread.currentThread().getName();
        log.debug("Thread '{}' haciendo CPU work pesado ({} iteraciones)...", threadName, iterations);

        long result = 0;
        for (int i = 0; i < (long) iterations * 500_000; i++) {
            result += i % 17;  // calculo sin sentido para simular CPU work
        }

        log.debug("Thread '{}' termino CPU work. Resultado: {}", threadName, result);
        return result;
    }

    // PROBLEMA #4: Llamadas secuenciales donde podrian ser paralelas
    // Cada llamada adicional suma el delay directamente al tiempo total
    public String callDatabaseQuery(int taskId) {
        String threadName = Thread.currentThread().getName();
        log.debug("Task {} - Thread '{}' esperando DB query...", taskId, threadName);

        try {
            Thread.sleep(200);  // simula query lenta a DB
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "ERROR: DB query interrumpida";
        }

        return "DB result para task-" + taskId;
    }
}
