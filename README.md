# Platform Threads Demo

Aplicación Spring Boot que demuestra los **problemas de performance** al usar Platform Threads con cargas de trabajo I/O-bound bajo alta concurrencia.

## Objetivo

Evidenciar por qué un pool fijo de Platform Threads se convierte en un cuello de botella cuando las tareas realizan operaciones bloqueantes (llamadas a APIs externas, queries a base de datos), y sentar las bases para comparar con Virtual Threads (Project Loom).

## Stack

- Java 21
- Spring Boot 3.2.5
- Lombok
- Spring Actuator

## El problema demostrado

El `TaskService` usa un pool fijo de **10 Platform Threads**. Cada tarea ejecuta:

1. Llamada a API externa simulada (~500ms bloqueante)
2. Query a base de datos simulada (bloqueante)
3. Cómputo en el mismo thread

Cuando se envían más de 10 tareas simultáneas, las extras **esperan en cola** hasta que un thread se libere. Cada thread bloqueado en I/O ocupa ~1MB de stack sin hacer trabajo útil.

## Endpoints

| Endpoint | Descripción |
|---|---|
| `GET /api/tasks?count=N` | Ejecuta N tareas con Platform Threads (máx 200) |
| `GET /api/threads/info` | Estado actual de los threads de la JVM |
| `GET /api/health` | Health check |
| `GET /actuator/threaddump` | Thread dump completo |
| `GET /actuator/metrics` | Métricas de la aplicación |

## Ejecución

```bash
./mvnw spring-boot:run
```

O con Maven instalado:

```bash
mvn spring-boot:run
```

## Pruebas de carga

```bash
# Sin problema: 10 tareas caben en el pool
curl "http://localhost:8080/api/tasks?count=10"

# Empieza el problema: 20 tareas extra esperan en cola
curl "http://localhost:8080/api/tasks?count=30"

# Tiempo muy alto: casi todas las tareas esperan turno
curl "http://localhost:8080/api/tasks?count=100"

# Ver threads bloqueados en tiempo real
curl http://localhost:8080/api/threads/info
```

## Configuración

```properties
# Pool de Tomcat limitado para evidenciar el problema
server.tomcat.threads.max=20
server.tomcat.threads.min-spare=5
```

El pool del executor de tareas está configurado en `ThreadConfig` con un fixed thread pool de 10.

## Resultado esperado

Con `count=10` el tiempo total será ~igual al tiempo de una sola tarea (ejecución paralela). Con `count=50` el tiempo total sera ~5x mayor, ya que las tareas se procesan en batches de 10.

## Siguiente paso

Migrar a **Virtual Threads** (Project Loom) para ver cómo el mismo código escala a miles de tareas concurrentes sin degradación de performance.