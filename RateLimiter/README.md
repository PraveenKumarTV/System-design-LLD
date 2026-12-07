# Basic Rate Limiter (Java)

## 1. Overview

A beginner-friendly Rate Limiter implementation using Core Java.

The system controls how many requests a user can make to a particular service within a specified time window.

**Current implementation:** Fixed Window Rate Limiting (simplified version).

### Features
- Multiple clients can use the same RateLimiter.
- Service-specific rate limits.
- Pluggable algorithm interface.
- Shared in-memory request counter.
- Returns `ALLOWED` or `REJECTED`.

## 2. Architecture

### Class Diagram

```mermaid
classDiagram
    class RLClient {
        +sendRequest(userId, serviceId)
    }

    class RateLimiter {
        +registerService(service)
        +checkRequest(userId, serviceId)
    }

    class Service {
        +serviceId
        +serviceName
        +requestLimit
        +algorithm
    }

    class Algorithm {
        <<interface>>
        +allowRequest(userId, serviceId)
    }

    class FixedWindow {
        +allowRequest(userId, serviceId)
    }

    class SharedStateStore {
        +getCount(key)
        +increment(key)
    }

    class RequestDecision {
        <<enumeration>>
        ALLOWED
        REJECTED
    }

    RLClient --> RateLimiter
    RateLimiter --> Service
    Service --> Algorithm
    RateLimiter --> Algorithm
    Algorithm <|.. FixedWindow
    FixedWindow --> SharedStateStore
    Algorithm --> RequestDecision
```

### Class Responsibilities

| Class | Responsibility |
|---|---|
| RLClient | Sends requests and receives decisions. |
| RateLimiter | Coordinates rate-limiting operations. |
| Service | Stores service-specific configuration. |
| Algorithm | Common interface for algorithms. |
| FixedWindow | Implements the Fixed Window strategy. |
| SharedStateStore | Maintains request counters. |
| RequestDecision | Represents ALLOWED or REJECTED. |

## 3. ER Diagram

The following represents a conceptual database design for a future persistent implementation. The current Java version uses in-memory objects instead.

```mermaid
erDiagram
    SERVICE ||--|| RATE_LIMIT_CONFIG : has
    ALGORITHM ||--o{ RATE_LIMIT_CONFIG : selected_by
    SERVICE ||--o{ REQUEST_COUNTER : maintains

    SERVICE {
        int service_id PK
        string service_name
    }

    ALGORITHM {
        int algorithm_id PK
        string algorithm_name
    }

    RATE_LIMIT_CONFIG {
        int config_id PK
        int service_id FK
        int algorithm_id FK
        int request_limit
        int time_window
    }

    REQUEST_COUNTER {
        int counter_id PK
        int service_id FK
        string user_id
        int request_count
        datetime window_start
    }
```

## 4. Request Flow

```text
User Request
     |
     v
  RLClient
     |
     v
 RateLimiter
     |
     v
   Service
     |
     v
  Algorithm
     |
     v
SharedStateStore
     |
     v
 ALLOWED / REJECTED
```

## 5. Project Structure

```text
RateLimiter/
├── Main.java
├── RLClient.java
├── RateLimiter.java
├── Service.java
├── Algorithm.java
├── FixedWindow.java
├── SharedStateStore.java
└── RequestDecision.java
```

## 6. Design Concepts

- **Strategy Pattern:** Different rate-limiting algorithms can implement the same `Algorithm` interface.
- **Encapsulation:** Each class has a specific responsibility.
- **Shared State:** Multiple clients use the same request counter.
- **Synchronization:** Java's `synchronized` keyword protects the simplified shared counter operations.

## 7. Future Improvements

- Implement actual time-window resets.
- Add Token Bucket and Sliding Window algorithms.
- Support concurrent requests safely.
- Introduce Redis for distributed shared state.
- Add configurable limits for individual users.

---

**Note:** This is an educational implementation. The current Fixed Window class does not yet reset counters based on time, and its synchronization is limited to a single Java process.
