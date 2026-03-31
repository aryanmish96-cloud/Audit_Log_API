# 🛡️ Audit Logging API

A robust, enterprise-ready Spring Boot backend for managing users with **automated audit logging** powered by **Spring AOP**.

[![Java Version](https://img.shields.io/badge/Java-21%2B-orange.svg)](https://www.oracle.com/java/technologies/downloads/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Database](https://img.shields.io/badge/Database-H2-blue.svg)](https://www.h2database.com/)

---

## 🚀 Overview

The **Audit Logging API** is designed to provide seamless monitoring of data access. Every time a user's information is retrieved via the API, the system automatically captures the event details—including the who, what, when, and where—without cluttering the business logic, thanks to **Aspect-Oriented Programming (AOP)**.

---

## 🏗️ Architecture & Workflow

The project follows a standard N-tier architecture with a decoupled AOP layer for cross-cutting concerns like auditing.

```mermaid
graph TD
    Client[📱 Client / curl] --> Controller[🎮 UserController]
    Controller --> Service[💼 UserService]
    Service --> Repo[🗄️ UserRepository]
    Repo --> DB[(💾 H2 Database)]
    
    subgraph "AOP Logging Layer"
    Aspect[🛡️ AuditAspect] -. Intercepts .-> Controller
    Aspect --> AuditRepo[🗄️ AuditLogRepo]
    AuditRepo --> DB
    end
```

### **The Logging Workflow**
1. **Request**: Client sends a `GET /users/{id}` request.
2. **Interception**: The `AuditAspect` detects the method execution on the `UserController`.
3. **Execution**: The normal business logic continues (fetching the user from the DB).
4. **Audit Capture**: Once the method returns successfully, the Aspect captures:
    - **User ID**: From the path variable.
    - **Endpoint**: The HTTP method and URI.
    - **Timestamp**: The exact server time.
5. **Persistence**: The audit entry is saved into the `audit_logs` table in the background.

---

## 🛠️ Tech Stack

- **Framework**: Spring Boot 3.4.3
- **Language**: Java 21 (Supports Java 25)
- **Persistence**: Spring Data JPA
- **Database**: H2 (In-Memory)
- **AOP**: Spring AOP (AspectJ)
- **Utilities**: Lombok (Clean Code)
- **Build Tool**: Apache Maven

---

## 🚥 API Endpoints

| Method | Endpoint | Description | Audit Triggered? |
| :-- | :-- | :-- | :-- |
| `POST` | `/users` | Create a new user | ❌ |
| `GET` | `/users` | List all users | ❌ |
| `GET` | `/users/{id}` | Fetch a specific user | ✅ **YES** |

---

## ⚡ Quick Start

### **Prerequisites**
- Java 21 or higher installed.
- Apache Maven installed (Path: `C:\Program Files\apache-maven-3.9.14`).

### **Running the Application**
Navigate to the root directory and run:
```powershell
& "C:\Program Files\apache-maven-3.9.14\bin\mvn.cmd" spring-boot:run
```

### **Testing the API**
**Create a User:**
```bash
curl -X POST http://localhost:8080/users -H "Content-Type: application/json" -d "{\"name\": \"Aryan Sharma\", \"email\": \"aryan@example.com\"}"
```

**Fetch User (Trigger Audit):**
```bash
curl http://localhost:8080/users/1
```

---

## 🔍 Inspections

### **H2 Console**
Monitor your data in real-time via the built-in console.
- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:auditdb`
- **User**: `sa` | **Password**: `password`

### **Audit Table Schema**
```sql
SELECT * FROM AUDIT_LOGS;
```
- `ID`: Primary key.
- `USER_ID`: ID of the accessed user.
- `ACTION_TYPE`: Always `READ` for this implementation.
- `TIMESTAMP`: When the access occurred.
- `ENDPOINT`: The specific API path called.

---

## 🤝 Clean Code Practices
- **Separation of Concerns**: Business logic is kept separate from auditing logic using AOP.
- **Dependency Injection**: Constructor-based injection via Lombok's `@RequiredArgsConstructor`.
- **Automatic Seeding**: `DataInitializer` ensures you have data to test immediately on startup.

---
Developed with ❤️ for high-integrity systems.
