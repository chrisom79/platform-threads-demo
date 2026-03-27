package com.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadConfig {

    private static final Logger log = LoggerFactory.getLogger(ThreadConfig.class);

    // PROBLEMA #1: Pool fijo de solo 10 threads
    // Bajo carga alta, las tareas se acumulan en la queue esperando
    // Los threads se bloquean en I/O pero no liberan el pool
    private static final int POOL_SIZE = 10;

    @Bean(name = "taskExecutor")
    public ExecutorService taskExecutor() {
        log.warn("Iniciando con Platform Threads - Fixed pool de {} threads", POOL_SIZE);
        log.warn("Problema: con mas de {} requests concurrentes, los demas esperan en cola", POOL_SIZE);
        return Executors.newFixedThreadPool(POOL_SIZE, r -> {
            Thread t = new Thread(r);
            t.setName("platform-thread-" + t.threadId());
            t.setDaemon(false);
            return t;
        });
    }
}
