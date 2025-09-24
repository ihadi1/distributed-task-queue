# Distributed Task Queue (Spring Boot + Java)

A lightweight **distributed task queue** built with **Spring Boot**, showcasing background job processing, retry logic, and a simple monitoring dashboard.

This project demonstrates:
- RESTful API for enqueuing tasks
- Worker threads with configurable retries & exponential backoff
- Support for different task types (quick, flaky, fail-fast)
- Task stats endpoint (processed, failed, queue depth)
- Simple **web dashboard** (HTML/JS) to monitor and enqueue jobs

---

## Getting Started

### Prerequisites
- Java 17+
- Maven (or use `./mvnw` wrapper included in project)

### Run the Application
```bash
./mvnw clean package
./mvnw spring-boot:run