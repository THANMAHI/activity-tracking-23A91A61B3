# Event-Driven User Activity Tracking Service

## Overview
This project is a high-performance, decoupled backend system designed to track real-time user activities (e.g., login, logout, page views) using an Event-Driven Architecture (EDA).

By utilizing RabbitMQ as a message broker and Spring Boot for microservices, the system ensures that the ingestion of events is non-blocking and highly scalable. The architecture separates the responsibility of receiving data (Producer) from the responsibility of data persistence (Consumer).

## 1. Architectural and Design Decisions

### Component Breakdown

- **Producer Service (Java/Spring Boot):** A RESTful API that validates incoming JSON payloads and publishes events to RabbitMQ. It returns an HTTP 202 Accepted status to the client, fulfilling the asynchronous processing requirement.

- **Message Broker (RabbitMQ):** Acts as the buffer between services. It ensures that even if the Consumer or Database is temporarily down, user activity events are not lost.

- **Consumer Service (Java/Spring Boot):** An asynchronous worker that subscribes to the user_activity_events queue, parses the data, and persists it into MySQL.

- **Database (MySQL):** Stores the activities with a JSON column type for the metadata field to allow for flexible, schema-less event details.

### Resilience and Error Handling

- **Connection Retries:** The Consumer is configured with a backoff policy to retry connections to RabbitMQ, preventing service crashes during the orchestration boot-up phase.

- **Active Queue Declaration:** Both services are capable of declaring the necessary queues. We specifically set missingQueuesFatal=false in the Consumer to ensure it waits for the broker to be ready.

- **Input Validation:** The Producer uses JSR-303 Bean Validation (@NotNull, @NotBlank) to ensure data integrity before the message enters the queue.

## 2. Implementation Details
### Technology Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.x (Web, Data JPA, AMQP)
- **Messaging**: RabbitMQ (AMQP 0-9-1)
- **Database**: MySQL 8.0
- **Orchestration**: Docker Compose

### Database Schema
The MySQL database is automatically initialized via db/init.sql.

```
CREATE TABLE user_activities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    timestamp DATETIME NOT NULL,
    metadata JSON
);
```

## 3. Setup and Execution
### Prerequisites
- Docker and Docker Desktop installed.
- Port 8000, 8001, 15672, and 3307 available.

## Quick Start
### 1. Environment Setup

```
Copy-Item .env.example .env
```
### 2. Run with Docker Compose:
```
docker-compose up --build
```

## 4. API Documentation
### Producer API
**Endpoint**: POST /api/v1/events/track

**Description**: Accepts user activity and publishes it to the queue

- **Request Body:**

```{
  "user_id": 123,
  "event_type": "page_view",
  "timestamp": "2026-03-06T20:00:00Z",
  "metadata": {
    "page_url": "/products/item-xyz",
    "session_id": "abc123"
  }
}
```

- **Success Response:** 202 Accepted

- **Error Response:** 400 Bad Request (If validation fails)

### Health Checks
- **Producer**: GET http://localhost:8000/health

- **Consumer**: GET http://localhost:8001/health

## 5. Testing
Automated tests are included to verify core functionality.

- **Run Producer Tests:**
```
docker-compose exec producer-service mvn test
```
- **Run Consumer Tests:**
```
docker-compose exec consumer-service mvn test
```

## 6.Challenges & Solutions
- **Challenge**: Port Conflict with local MySQL.

Solution: Mapped the container's internal 3306 port to the host's 3307 port in docker-compose.yml.

- **Challenge**: Consumer starting before RabbitMQ was ready.

Solution: Implemented Docker Health Checks and configured Spring RabbitMQ connection retries with a 5000ms initial interval.

- **Challenge**: Flexible Metadata storage.

Solution: Utilized the MySQL JSON data type and Jackson's ObjectMapper to store complex Java Maps as queryable JSON strings.

## Demon Video
[Video](https://drive.google.com/file/d/1q4pofbdfjLkEkD6-53T46zywWBL32kH5/view?usp=sharing)
