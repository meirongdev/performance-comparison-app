# Performance Comparison Application

This project is designed to compare the performance of traditional threads, virtual threads, and WebFlux in a Spring Boot application. The application simulates various scenarios to measure the efficiency and responsiveness of each threading model.

## Project Structure

```
performance-comparison-app
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── performance
│   │   │               ├── PerformanceApplication.java
│   │   │               ├── controller
│   │   │               │   ├── MvcController.java
│   │   │               │   └── WebFluxController.java
│   │   │               └── service
│   │   │                   └── SimulationService.java
│   │   └── resources
│   │       └── application.yaml
│   └── test
│       └── java
│           └── com
│               └── example
│                   └── performance
├── k6
│   ├── mvc-test.js
│   ├── mvc-vt-test.js
│   └── webflux-test.js
├── docker-compose.yml
├── Dockerfile
├── Makefile
├── pom.xml
└── README.md
```

## Purpose

The purpose of this application is to conduct experiments that highlight the differences in performance characteristics between:

1. **Traditional Threads**: Using Java's standard threading model to handle requests.
2. **Virtual Threads**: Utilizing Java's Project Loom features to manage lightweight threads.
3. **WebFlux**: Implementing a reactive programming model to handle asynchronous requests.

## How to Run the Experiments

### Option 1: Run with Docker Compose (Recommended)

1. **Build the Application and Docker Image**:
   ```bash
   make build/image
   ```

2. **Start All Three Scenarios**:
   ```bash
   make compose/up
   ```
   This will start three containers:
   - `bench-platform` (port 8081): Traditional platform threads with `SPRING_THREADS_VIRTUAL_ENABLED=false`
   - `bench-virtual` (port 8082): Virtual threads with `SPRING_THREADS_VIRTUAL_ENABLED=true`
   - `bench-webflux` (port 8083): WebFlux reactive mode

3. **Run Performance Tests with k6**:
   ```bash
   # Test MVC with platform threads
   make k6/run-mvc
   
   # Test MVC with virtual threads
   make k6/run-mvc-vt
   
   # Test WebFlux
   make k6/run-webflux
   ```
   
   Reports will be generated in the `target/` directory as HTML files.

4. **Stop All Containers**:
   ```bash
   make compose/down
   ```

### Option 2: Run Locally

1. **Build the Project**:
   ```bash
   mvn clean package -DskipTests
   ```

2. **Run with Platform Threads**:
   ```bash
   java -jar target/performance-comparison-app-0.0.1-SNAPSHOT.jar
   ```
   Or configure in `application.yaml`:
   ```yaml
   spring:
     threads:
       virtual:
         enabled: false
   ```

3. **Run with Virtual Threads**:
   Set `spring.threads.virtual.enabled=true` in `application.yaml` and restart.

4. **Access the Endpoints**:
   - MVC endpoint: `http://localhost:8080/mvc?query=test`
   - WebFlux endpoint: `http://localhost:8080/webflux?query=test`

5. **Run Load Tests**:
   ```bash
   # Install k6 if not already installed
   make k6/install
   
   # Run tests (update port in k6 scripts if running locally)
   k6 run k6/mvc-test.js
   ```

## Key Configuration

### Virtual Threads
Virtual threads are enabled/disabled via the Spring Boot property:
```yaml
spring:
  threads:
    virtual:
      enabled: true  # or false
```

Or via environment variable:
```bash
SPRING_THREADS_VIRTUAL_ENABLED=true
```

### Simulation Service
The `SimulationService` simulates a blocking I/O operation with `Thread.sleep(1000)` (1 second). This allows virtual threads to demonstrate their advantage in handling many concurrent blocking operations.

### Docker Resource Limits
Each container in `docker-compose.yml` is limited to:
- Memory: 512MB
- CPU: 0.5 core

This simulates resource-constrained environments where virtual threads show the most benefit.

## Dependencies

This project uses Spring Boot 3.5.7 and requires:
- **Java 21** (LTS)
- **Maven 3.9+**
- **Docker** (for containerized testing)
- **k6** (for load testing)

## Performance Analysis

### When Virtual Threads Show Advantage
Virtual threads excel in scenarios with:
- **High concurrency** (hundreds or thousands of concurrent requests)
- **Long blocking operations** (I/O waits, network calls, database queries)
- **Resource-constrained environments** (limited CPU/memory)

### When Traditional Threads May Perform Similarly
In low-load scenarios or with very short blocking times (< 100ms), virtual threads may not show significant advantage due to:
- Scheduling and allocation overhead
- JIT warm-up differences
- Synchronous logging or shared resource contention

### Interpreting k6 Results
Look for these metrics in the generated HTML reports:
- **RPS (Requests Per Second)**: Throughput capability
- **p(95), p(99), p(99.9)**: High percentile latencies
- **Failed requests**: Error rate under load

Compare the three scenarios:
1. **Platform threads**: May struggle at high concurrency (> 200 VUs)
2. **Virtual threads**: Should maintain low latency even at 300+ VUs
3. **WebFlux**: Should show consistent performance with reactive patterns

## Conclusion

This application demonstrates that virtual threads are most beneficial for I/O-bound workloads with high concurrency. The containerized setup with k6 load testing provides reproducible benchmarks to understand threading model trade-offs in real-world scenarios.
