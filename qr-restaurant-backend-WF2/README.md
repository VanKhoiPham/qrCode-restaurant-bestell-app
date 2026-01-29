# QR Restaurant Backend

This is the backend service for the QR Restaurant system, a modern solution for digital restaurant management. It powers the customer ordering experience, kitchen display system, and manager dashboard.

## Overview

The QR Restaurant Backend is built using **Java 21** and **Quarkus**, ensuring high performance and low memory footprint. It manages the core logic for menu items, orders, tables, promotions, and staff authentication.

## Key Features

- **Digital Menu**: Dynamic menu management with categories and item details.
- **QR Code Ordering**: Customers scan QR codes at tables to view menus and place orders directly.
- **Real-time Kitchen Interface**: Orders are pushed instantly to the kitchen staff via WebSockets.
- **Management Dashboard**: comprehensive tools for managers to handle staff, bills, revenue reports, and promotions.
- **Promotion Engine**: Flexible system to create and apply various promotional types (e.g., Happy Hour, item-specific discounts).
- **Authentication**: Role-based access control (Manager, Waiter, Kitchen) using JWT.

## Technology Stack

- **Framework**: [Quarkus](https://quarkus.io/) (Supersonic Subatomic Java)
- **Language**: Java 21
- **Database**: 
    - PostgreSQL (Production ready)
    - H2 (In-memory for development)
- **Persistance**: Hibernate ORM with Panache
- **API**: Jakarta REST (RESTEasy Reactive)
- **Real-time**: WebSockets
- **Documentation**: OpenAPI / Swagger UI

## Getting Started

### Prerequisites

- **Java JDK 21** or later
- **Maven** (included via wrapper)
- **Git**

### Running in Development Mode

The easiest way to run the application is in Quarkus dev mode, which offers live reload.

```shell
./mvnw quarkus:dev
```

Once running:
- **API Base**: `http://localhost:8080/`
- **Swagger UI**: `http://localhost:8080/q/swagger-ui/`
- **Dev UI**: `http://localhost:8080/q/dev/`

### Packaging the Application

To build the application for production (creates a runnable JAR):

```shell
./mvnw package
```

Run the packaged application:

```shell
java -jar target/quarkus-app/quarkus-run.jar
```

## Project Structure

- `src/main/java`: Java source code organized by feature (e.g., `com.example.menu`, `com.example.order`).
- `src/main/resources`: Configuration files (`application.properties`) and SQL scripts (`import.sql` for data seeding).

## API Documentation

The full API specification is available via Swagger UI when the application is running. This provides interactive documentation for all REST endpoints, including:
- `/auth`: Authentication and login.
- `/menu`: Menu retrieval and management.
- `/orders`: Order placement and tracking.
- `/promotions`: Discount management.
