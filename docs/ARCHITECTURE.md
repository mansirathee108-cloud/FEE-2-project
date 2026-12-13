# Oakridge City Backend - Architecture Documentation

## Overview

This document describes the architecture of the Oakridge City Java backend, a refactored version of the original monolithic `SimpleServer.java` into a proper layered architecture demonstrating OOP, JDBC, Collections, Multithreading, Exception Handling, and File I/O concepts.

## Package Structure

```
com.oakridge
├── model           # Entity classes (POJOs)
├── dao             # Data Access Objects
├── service         # Business logic layer
├── handler         # HTTP request handlers
├── util            # Utility classes
├── exception       # Custom exception hierarchy
└── OakridgeServer  # Main entry point
```

## Layer Responsibilities

### Model Layer (`com.oakridge.model`)
Plain Old Java Objects (POJOs) representing database entities:
- **User** - User accounts with roles (MAYOR, POLICE, RESTAURANT, CITIZEN)
- **Submission** - City submissions/complaints (FIR, Anti-Bribery, Food, Security)
- **Feedback** - Restaurant feedback with ratings
- **Appointment** - Health appointments
- **PanicState** - City panic mode state
- **Stats** - Dashboard and safety statistics
- **Report hierarchy** - Abstract `Report` with `FirReport`, `BriberyReport`, `FoodReport`
- **Auditable** - Interface for audit trail

### DAO Layer (`com.oakridge.dao`)
Data Access Objects providing CRUD operations:
- **DatabasePool** - Thread-safe connection pool (max 10 connections)
- **UserDao** - User authentication and management
- **SubmissionDao** - Role-based submission queries
- **FeedbackDao** - Restaurant feedback operations
- **AppointmentDao** - Health appointment management
- **PanicDao** - Panic state persistence
- **StatsDao** - Statistics from database views

### Service Layer (`com.oakridge.service`)
Business logic with Collections and Streams:
- **AuthService** - Login, token validation, logout
- **SubmissionService** - Submission CRUD with role-based filtering using Streams
- **FeedbackService** - Feedback management with average rating calculation
- **AppointmentService** - Appointment scheduling with PriorityQueue
- **PanicService** - Panic mode with role authorization (MAYOR/POLICE only)
- **StatsService** - Dashboard and safety index aggregation
- **ExportService** - CSV export/import functionality
- **TokenManager** - Thread-safe token storage using ConcurrentHashMap

### Handler Layer (`com.oakridge.handler`)
HTTP request handlers extending `BaseHandler`:
- **AuthHandler** - `/api/auth/login`, `/api/auth/logout`, `/api/auth/me`
- **SubmissionHandler** - `/api/submissions` (GET, POST)
- **FeedbackHandler** - `/api/feedback` (GET, POST)
- **AppointmentHandler** - `/api/appointments` (GET, POST)
- **PanicHandler** - `/api/panic` (GET, POST)
- **StatsHandler** - `/api/stats/dashboard`, `/api/stats/safety`
- **ReportHandler** - `/api/reports` (GET) - polymorphic processing

### Utility Layer (`com.oakridge.util`)
- **JsonUtil** - Manual JSON serialization (no external libraries)
- **CorsUtil** - CORS preflight handling for frontend integration
- **FileUtil** - File I/O operations with BufferedReader/Writer
- **Validator** - Input validation with custom exceptions
- **TokenManager** - Thread-safe token storage
- **ReportGenerator** - Generic reporting with generics

### Exception Layer (`com.oakridge.exception`)
- **OakridgeException** - Base runtime exception
- **AuthenticationException** - 401 Unauthorized
- **ValidationException** - 400 Bad Request
- **DatabaseException** - 500 Internal Server Error
- **AuthorizationException** - 403 Forbidden

## Data Flow

```
HTTP Request → CorsUtil (OPTIONS) → BaseHandler
    → Extract Token → TokenManager.validateToken()
    → Service Layer (business logic)
    → DAO Layer (PreparedStatement)
    → MariaDB (oakridge_city)
    → Model Objects → JsonUtil → HTTP Response
```

## Thread Model

- **HTTP Server**: `HttpServer` with fixed thread pool (10 threads)
- **Connection Pool**: Synchronized `DatabasePool` with 10 connections
- **Token Storage**: `ConcurrentHashMap<String, Integer>` for thread-safe token operations
- **Log Queue**: Producer-consumer with `wait()`/`notify()` for async logging
- **Shutdown Hook**: Graceful cleanup of pool, tokens, and server

## Design Patterns Used

1. **DAO Pattern** - Separates data access from business logic
2. **Factory Method** - `Report.fromSubmission()` creates appropriate subclass
3. **Strategy Pattern** - Role-based filtering in `SubmissionService`
4. **Singleton** - `DatabasePool`, `TokenManager` via holder pattern
5. **Template Method** - `BaseHandler` provides common HTTP handling

## OOP Concepts Demonstrated

- **Inheritance**: `Report` → `FirReport`/`BriberyReport`/`FoodReport`
- **Polymorphism**: `List<Report>` processed uniformly with `instanceof` pattern matching
- **Abstract Classes**: `Report` with abstract `getType()`
- **Interfaces**: `Auditable` implemented by `User`, `Submission`, `Report`
- **Constructor Chaining**: `super()` in all Report subclasses
- **Comparable**: `Report` implements `Comparable<Report>` by date
- **Generics**: `Dao<T, ID>`, `ReportGenerator.countBy()`

## JDBC Patterns

- **PreparedStatement** for all queries (SQL injection prevention)
- **Connection Pooling** with synchronized access
- **Try-with-resources** for automatic resource management
- **Transaction-like** operations in services

## Collections Usage

- `ArrayList` - Ordered collections (submissions, feedback)
- `HashSet` - Unique sources in `SubmissionService.getUniqueSources()`
- `TreeSet` - Sorted ratings (demonstrated in services)
- `PriorityQueue` - Appointment scheduling by date
- `ConcurrentHashMap` - Thread-safe token storage
- `LinkedHashMap` - LRU token cache (TokenManager)
- Streams - `filter`, `map`, `collect`, `groupingBy`, `counting`

## Multithreading

- **ExecutorService** - Fixed thread pool (10 threads) for HTTP requests
- **Synchronized** - `DatabasePool` get/release methods
- **ConcurrentHashMap** - Token storage without explicit synchronization
- **wait()/notify()** - Log queue producer-consumer
- **Thread.sleep()** - Simulated async operations
- **join()/interrupt()** - Graceful shutdown

## Exception Handling

- Custom exception hierarchy with cause preservation
- Centralized mapping in `BaseHandler`:
  - `ValidationException` → 400
  - `AuthenticationException` → 401
  - `AuthorizationException` → 403
  - `DatabaseException` → 500
  - Generic → 500

## File I/O

- **BufferedReader/Writer** - CSV read/write
- **FileReader/FileWriter** - Character streams
- **FileInputStream/FileOutputStream** - Byte streams (demonstrated)
- **StreamTokenizer** - CSV parsing
- **ExportService** - Export submissions, feedback, appointments to CSV
- **Import** - CSV import with validation

## Security (Minimal - Student Level)

- SHA-256 password hashing with salt: `SHA2(CONCAT(password, 'salt'), 256)`
- UUID tokens in `sessionStorage` / Bearer header
- Role-based access control (MAYOR, POLICE, RESTAURANT, CITIZEN)
- CORS headers for frontend integration
- Input validation before DB operations

## Configuration

- **Port**: 8081
- **Database**: `oakridge_city` on localhost:3306
- **User**: `oakridge_user` / `secure_password`
- **Max Connections**: 10
- **Thread Pool**: 10 threads

## Running the Server

```bash
./run.sh
# Or manually:
javac -cp ".:mariadb-java-client.jar" -d out src/main/java/com/oakridge/**/*.java
java -cp "out:mariadb-java-client.jar" com.oakridge.OakridgeServer
```

## API Endpoints

| Method | Endpoint | Auth | Roles |
|--------|----------|------|-------|
| POST | /api/auth/login | No | All |
| POST | /api/auth/logout | Yes | All |
| GET | /api/auth/me | Yes | All |
| GET | /api/submissions | Yes | All (filtered) |
| POST | /api/submissions | Yes | CITIZEN |
| GET | /api/feedback | Yes | All |
| POST | /api/feedback | Yes | CITIZEN |
| GET | /api/appointments | Yes | All (filtered) |
| POST | /api/appointments | Yes | CITIZEN |
| GET | /api/panic | Yes | MAYOR, POLICE |
| POST | /api/panic | Yes | MAYOR, POLICE |
| GET | /api/stats/dashboard | Yes | MAYOR |
| GET | /api/stats/safety | Yes | MAYOR, POLICE |
| GET | /api/reports | Yes | MAYOR, POLICE |
| GET | /api/export/submissions | Yes | MAYOR |