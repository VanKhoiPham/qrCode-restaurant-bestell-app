# QR Restaurant Backend Architecture Documentation

## Project Overview

**QR Restaurant Backend** is a backend application for a QR-based restaurant system, built with **Quarkus Framework** (version 3.29.2) and Java 21.

### Main Goals
- Table management
- Guest session management
- Menu management
- Order management
- Payment and billing management
- Real-time kitchen communication

---

## Tech Stack

### Framework and Core Technologies
- **Quarkus 3.29.2**: Supersonic Subatomic Java Framework
- **Java 21**: JDK version
- **Maven**: Build tool and dependency management
- **PostgreSQL**: Production database
- **H2**: In-memory database for development/testing

### Main Dependencies

#### Persistence and Database
- `quarkus-hibernate-orm-panache`: ORM with Active Record pattern
- `quarkus-jdbc-postgresql`: PostgreSQL driver
- `quarkus-jdbc-h2`: H2 database driver
- `quarkus-flyway`: Database migration tool

#### Web and REST
- `quarkus-rest-jackson`: REST API with Jackson serialization
- `quarkus-websockets`: WebSocket support
- `quarkus-vertx`: Reactive programming with Vert.x
- `quarkus-smallrye-openapi`: OpenAPI/Swagger documentation
- `quarkus-swagger-ui`: Swagger UI interface

#### Security
- `quarkus-security`: Core security features
- `quarkus-elytron-security-properties-file`: File-based security

#### Validation and Utilities
- `quarkus-hibernate-validator`: Bean validation
- `quarkus-arc`: CDI (Dependency Injection)

#### Testing
- `quarkus-junit5`: JUnit 5 testing support
- `rest-assured`: REST API testing

---

## Project Directory Structure

```
qr-restaurant-backend-antigravity/
|
|-- src/
|   |-- main/
|   |   |-- java/com/example/
|   |   |   |-- common/               # Shared domain models and enums
|   |   |   |-- dto/                  # Data Transfer Objects (legacy)
|   |   |   |-- exception/            # Global exception handling
|   |   |   |-- guestsession/         # Guest session module
|   |   |   |-- menu/                 # Menu management module
|   |   |   |-- order/                # Order management module
|   |   |   |-- payment/              # Payment and billing module
|   |   |   |-- table/                # Table management module
|   |   |   |-- rating/               # Rating service (placeholder)
|   |   |   |-- DataSeeder.java       # Initial data seeding
|   |   |   |-- ExampleResource.java  # Example endpoint
|   |   |   |-- StartWebSocket.java   # WebSocket starter
|   |   |
|   |   |-- resources/
|   |   |   |-- application.properties  # Configuration
|   |   |   |-- import.sql             # SQL seed data
|   |   |   `-- db/migration/          # Flyway migrations
|   |   |
|   |   `-- docker/                    # Docker configuration
|   |
|   `-- test/                          # Test files
|
|-- pom.xml                            # Maven configuration
|-- README.md                          # Project documentation
`-- Document/                          # Project documents
```

---

## Layered Architecture

Each module follows a **4-layer architecture**:

```
+--------------------------------------+
| REST Layer (rest/)                   | <- HTTP endpoints, DTOs, resources
+--------------------------------------+
| Service Layer (service/)             | <- Business logic
+--------------------------------------+
| Repository Layer (repository/)       | <- Data access (Panache)
+--------------------------------------+
| Model Layer (model/)                 | <- JPA entities
+--------------------------------------+
```

### Layer Descriptions

#### 1. **Model Layer** (`model/`)
- Defines JPA entities
- Extends `PanacheEntity` to get auto ID and basic CRUD methods
- Contains relationships (OneToMany, ManyToOne, etc.)

#### 2. **Repository Layer** (`repository/`)
- Extends `PanacheRepository<Entity>`
- Contains complex custom queries
- Data access abstraction

#### 3. **Service Layer** (`service/`)
- Business logic
- Transaction management (`@Transactional`)
- Orchestration across multiple repositories

#### 4. **REST Layer** (`rest/`)
- REST endpoints (`@Path`, `@GET`, `@POST`, etc.)
- Request/Response DTOs
- Input validation (`@Valid`)
- HTTP status codes and error handling

---

## Module Details

### 1. **Common Module** (`com.example.common`)

Shared domain models and enums used across modules.

#### Domain Enums
```
common/domain/
|-- OrderStatus.java       # NEW, IN_PROGRESS, READY, DONE, PAID, CANCELED
|-- BillStatus.java        # OPEN, PARTIALLY_PAID, PAID, CANCELED
|-- PaymentStatus.java     # PENDING, COMPLETED, FAILED, REFUNDED
`-- PaymentMethod.java     # CASH, CARD, E_WALLET
```

**OrderStatus** has `canTransitTo()` to validate state transitions:
- `NEW` -> `IN_PROGRESS` or `CANCELED`
- `IN_PROGRESS` -> `READY`, `DONE`, or `CANCELED`
- `READY` -> `DONE` or `CANCELED`
- `DONE` -> `PAID`

---

### 2. **Table Module** (`com.example.table`)

Manages table information for the restaurant.

#### Structure
```
table/
|-- model/Table.java              # Entity
|-- repository/TableRepository.java
|-- service/TableService.java
`-- rest/
    |-- TableResource.java        # REST endpoints
    `-- TableResponse.java        # DTO
```

#### Key Features
- **Model**: `Table` entity with `code` (unique) and `name`
- **Repository**: Custom query `findByCode(String code)`
- **Service**: Business logic for table operations
- **API Endpoints**:
  - `GET /api/tables` - Get all tables
  - `GET /api/tables/{code}` - Get table info by code

---

### 3. **Guest Session Module** (`com.example.guestsession`)

Manages guest sessions per table.

#### Structure
```
guestsession/
|-- model/GuestSession.java
|-- repository/GuestSessionRepository.java
|-- service/GuestSessionService.java
`-- rest/
    |-- GuestSessionResource.java
    |-- CreateGuestSessionRequest.java
    `-- GuestSessionResponse.java
```

#### Key Features
- **Model**:
  - Each guest has one session linked to a table
  - `nickname` (display name)
  - `active` (boolean) indicates whether the session is still active
  
- **Service**:
  - `listActiveByTableCode()`: List active guests at a table
  - `createForTable()`: Create a new session for a guest
  - `close()`: Close a session

- **API Endpoints**:
  - `POST /api/guest-sessions` - Create new session
  - `GET /api/guest-sessions/table/{code}` - Get sessions by table
  - `POST /api/guest-sessions/{id}/close` - Close session

---

### 4. **Menu Module** (`com.example.menu`)

Manages menu items.

#### Structure
```
menu/
|-- model/MenuItem.java
|-- repository/MenuItemRepository.java
|-- service/MenuService.java
`-- rest/
    |-- MenuResource.java
    `-- MenuItemResponse.java
```

#### Key Features
- **Model**:
  - `name`: Item name
  - `price`: Price (BigDecimal)
  - `active`: Whether the item is available

- **Repository**:
  - `listActive()`: List active items

- **Service**:
  - `listActive()`: Business logic for menu listing

- **API Endpoints**:
  - `GET /api/menu` - Get active menu items

---

### 5. **Order Module** (`com.example.order`)

Most complex module: order management and kitchen communication.

#### Structure
```
order/
|-- model/OrderItem.java
|-- repository/OrderItemRepository.java
|-- service/OrderService.java
|-- logic/KitchenOrderItemBroadcaster.java  # Real-time broadcasting
`-- rest/
    |-- OrderResource.java
    |-- CreateOrderRequest.java
    |-- UpdateOrderStatusRequest.java
    |-- OrderItemResponse.java
    |-- KitchenOrderItemEvent.java          # SSE event DTO
    `-- KitchenOrderItemSseResource.java    # SSE endpoint
```

#### Key Features

##### Model: OrderItem
```java
- guestSession: ManyToOne
- table: ManyToOne
- menuItem: ManyToOne
- quantity: int
- note: String
- status: OrderStatus (enum)
- createdAt: LocalDateTime
```

##### Service: OrderService
**Main methods**:
1. `placeOrders()`: Create multiple order items at once
   - Validate guest session
   - Validate menu items
   - Persist orders
   - Broadcast events to kitchen via SSE
   
2. `listBySession()`: Get orders for a guest session
3. `listForKitchen()`: Get orders by status (kitchen screen)
4. `updateStatus()`: Update order status
   - Validate state transition using `OrderStatus.canTransitTo()`
   - Broadcast event

##### Real-time Communication: KitchenOrderItemBroadcaster
- Uses **Mutiny BroadcastProcessor**
- Publishes events when new orders arrive or status changes
- Streams events to clients via SSE

##### API Endpoints
- `POST /api/orders` - Create new order
- `GET /api/orders/session/{guestSessionId}` - Get orders by session
- `GET /api/orders/kitchen?status=NEW` - Get kitchen orders
- `PATCH /api/orders/{id}/status` - Update order status
- `GET /api/orders/kitchen/stream` - **SSE endpoint** for real-time updates

---

### 6. **Payment Module** (`com.example.payment`)

Manages billing and payments.

#### Structure
```
payment/
|-- model/
|   |-- Bill.java
|   |-- BillItem.java
|   `-- Payment.java
|-- repository/
|   |-- BillRepository.java
|   |-- BillItemRepository.java
|   `-- PaymentRepository.java
|-- service/BillingService.java
`-- rest/
    |-- BillResource.java
    |-- PaymentResource.java
    |-- CreateBillRequest.java
    |-- AddBillItemRequest.java
    `-- RegisterPaymentRequest.java
```

#### Key Features

##### Models

**Bill**:
```java
- table: ManyToOne (required)
- guestSession: ManyToOne (optional, null = bill for entire table)
- status: BillStatus
- subtotal, discountAmount, totalAmount: BigDecimal
- currency: String (default "EUR")
- items: OneToMany<BillItem>
- payments: OneToMany<Payment>
- createdAt, closedAt: OffsetDateTime
```

**BillItem**:
```java
- bill: ManyToOne
- menuItem: ManyToOne
- description: String
- quantity: int
- unitPrice, totalPrice: BigDecimal
```

**Payment**:
```java
- bill: ManyToOne
- amount: BigDecimal
- method: PaymentMethod (CASH, CARD, E_WALLET)
- provider: String
- transactionRef: String
- status: PaymentStatus
- paidAt: OffsetDateTime
```

##### Service: BillingService

**Main methods**:

1. `createBill(tableId, guestSessionId, note)`:
   - If `guestSessionId == null`: create bill for the whole table
   - If `guestSessionId != null`: create bill for a specific guest
   - Automatically convert all `OrderItem` into `BillItem`
   - Calculate `subtotal` and `totalAmount`

2. `addItemToBill()`: Add item to existing bill

3. `registerPayment()`:
   - Create payment record
   - Update bill status (OPEN -> PARTIALLY_PAID -> PAID)
   - Auto-close bill if fully paid

4. `closeBill()`: Close bill

5. **Private methods**:
   - `recalcBillTotals()`: Recalculate totals from database
   - `updateBillStatusFromPayments()`: Update bill status based on payments

##### API Endpoints

**Bill**:
- `POST /api/bills` - Create new bill
- `GET /api/bills/{id}` - Get bill info
- `POST /api/bills/{id}/items` - Add item to bill

**Payment**:
- `POST /api/payments` - Register new payment
- `GET /api/bills/{billId}/payments` - Get payments for a bill

---

### 7. **Rating Module** (`com.example.rating`)

Placeholder module for ratings (not fully implemented).

---

## Data Flow and Interaction Patterns

### 1. Order Flow

```mermaid
sequenceDiagram
    participant Client
    participant OrderResource
    participant OrderService
    participant GuestSessionRepo
    participant MenuItemRepo
    participant OrderItemRepo
    participant KitchenBroadcaster
    participant KitchenSSE

    Client->>OrderResource: POST /api/orders
    OrderResource->>OrderService: placeOrders(sessionId, items)
    OrderService->>GuestSessionRepo: findById(sessionId)
    GuestSessionRepo-->>OrderService: GuestSession
    
    loop For each menu item
        OrderService->>MenuItemRepo: findById(menuItemId)
        MenuItemRepo-->>OrderService: MenuItem
        OrderService->>OrderItemRepo: persist(OrderItem)
        OrderService->>KitchenBroadcaster: publish(NEW_ITEM event)
        KitchenBroadcaster->>KitchenSSE: broadcast to clients
    end
    
    OrderService-->>OrderResource: List<OrderItem>
    OrderResource-->>Client: 201 CREATED + OrderItemResponse[]
```

### 2. Kitchen Update Flow (Order Status)

```mermaid
sequenceDiagram
    participant Kitchen
    participant OrderResource
    participant OrderService
    participant OrderItemRepo
    participant KitchenBroadcaster
    participant Clients

    Kitchen->>OrderResource: PATCH /api/orders/{id}/status
    OrderResource->>OrderService: updateStatus(id, targetStatus)
    OrderService->>OrderItemRepo: findById(id)
    OrderItemRepo-->>OrderService: OrderItem
    
    OrderService->>OrderService: validate canTransitTo()
    OrderService->>OrderItemRepo: update status
    OrderService->>KitchenBroadcaster: publish(STATUS_CHANGED event)
    KitchenBroadcaster->>Clients: SSE broadcast
    
    OrderService-->>OrderResource: Updated OrderItem
    OrderResource-->>Kitchen: 200 OK + OrderItemResponse
```

### 3. Payment Flow

```mermaid
sequenceDiagram
    participant Client
    participant BillResource
    participant BillingService
    participant BillRepo
    participant OrderItemRepo
    participant BillItemRepo

    Client->>BillResource: POST /api/bills
    BillResource->>BillingService: createBill(tableId, sessionId, note)
    
    BillingService->>BillRepo: persist(Bill - OPEN)
    BillingService->>OrderItemRepo: listBySession() or listByTable()
    OrderItemRepo-->>BillingService: List<OrderItem>
    
    loop For each OrderItem
        BillingService->>BillItemRepo: persist(BillItem)
    end
    
    BillingService->>BillingService: recalcBillTotals()
    BillingService-->>BillResource: Bill with items
    BillResource-->>Client: 201 CREATED + Bill

    Note over Client,BillResource: Later: Register Payment
    Client->>BillResource: POST /api/payments
    BillResource->>BillingService: registerPayment(...)
    BillingService->>BillingService: updateBillStatusFromPayments()
    Note over BillingService: Auto-update: OPEN -> PARTIALLY_PAID -> PAID
```

---

## WebSocket and SSE Implementation

### Server-Sent Events (SSE) for Kitchen

**File**: `KitchenOrderItemSseResource.java`

```java
@GET
@Path("/kitchen/stream")
@Produces(MediaType.SERVER_SENT_EVENTS)
public Multi<KitchenOrderItemEvent> streamKitchen() {
    return kitchenBroadcaster.stream();
}
```

**Broadcasting Logic**: `KitchenOrderItemBroadcaster.java`
- Uses `BroadcastProcessor<KitchenOrderItemEvent>` from Mutiny
- `publish()`: Send event to all subscribers
- `stream()`: Returns `Multi<Event>` for SSE subscribe

**Event Types**:
- `NEW_ITEM`: When a new order arrives
- `STATUS_CHANGED`: When order status changes

**Event Payload**: `KitchenOrderItemEvent`
```java
{
  "id": orderId,
  "tableId": ...,
  "tableName": ...,
  "guestSessionId": ...,
  "guestAlias": ...,
  "menuItemId": ...,
  "menuItemName": ...,
  "quantity": ...,
  "note": ...,
  "status": "NEW",
  "createdAt": ...,
  "eventType": "NEW_ITEM" or "STATUS_CHANGED"
}
```

---

## Configuration

### Application Properties

File: `src/main/resources/application.properties`

**Key configurations**:
- Database connections (PostgreSQL production, H2 dev)
- Hibernate settings
- Flyway migrations
- CORS configuration
- Security settings

---

## Database Schema

### Core Tables

#### `tables`
- `id` (PK)
- `code` (unique)
- `name`

#### `guest_sessions`
- `id` (PK)
- `table_id` (FK)
- `nickname`
- `active` (boolean)
- `created_at`

#### `menu_items`
- `id` (PK)
- `name`
- `price`
- `active`

#### `order_items`
- `id` (PK)
- `guest_session_id` (FK)
- `table_id` (FK)
- `menu_item_id` (FK)
- `quantity`
- `note`
- `status` (enum)
- `created_at`

#### `bills`
- `id` (PK)
- `table_id` (FK)
- `guest_session_id` (FK, nullable)
- `status` (enum)
- `subtotal`
- `discount_amount`
- `total_amount`
- `currency`
- `created_at`
- `closed_at`
- `note`

#### `bill_items`
- `id` (PK)
- `bill_id` (FK)
- `menu_item_id` (FK)
- `description`
- `quantity`
- `unit_price`
- `total_price`

#### `payments`
- `id` (PK)
- `bill_id` (FK)
- `amount`
- `method` (enum)
- `provider`
- `transaction_ref`
- `status` (enum)
- `paid_at`

---

## Data Seeding

**File**: `DataSeeder.java`

Runs automatically at app start (`@Observes StartupEvent`):
- Create 2 sample tables (T1, T2)
- Create 4 sample menu items:
  - Peach Lemongrass Tea (45,000 VND)
  - Iced Milk Coffee (30,000 VND)
  - Matcha Latte (50,000 VND)
  - Brown Sugar Bubble Milk Tea (55,000 VND)

---

## Security

- File-based security with `quarkus-elytron-security-properties-file`
- Configuration in `application.properties`
- Ready for role-based access control (RBAC) for Manager/Kitchen/Guest

---

## API Documentation

### Swagger UI

Access: `http://localhost:8080/q/swagger-ui/`

Auto-generated from OpenAPI annotations.

### Dev UI

Quarkus Dev UI: `http://localhost:8080/q/dev/`

---

## Testing

- **Framework**: JUnit 5
- **REST Testing**: REST Assured
- Test files in `src/test/`

---

## Deployment and Running

### Development Mode
```bash
./mvnw quarkus:dev
```

### Package
```bash
./mvnw package
```

### Run
```bash
java -jar target/quarkus-app/quarkus-run.jar
```

### Docker
Docker configuration in `src/main/docker/`

---

## Patterns and Best Practices

### 1. **Active Record Pattern**
- All entities extend `PanacheEntity`
- Built-in CRUD methods: `persist()`, `findById()`, `listAll()`, etc.

### 2. **Repository Pattern**
- Custom repositories extend `PanacheRepository<T>`
- Encapsulate complex queries

### 3. **Service Layer**
- Business logic separation
- Transaction boundaries (`@Transactional`)
- Orchestration layer

### 4. **DTO Pattern**
- Request DTOs for input validation
- Response DTOs for API responses
- Separation of concerns

### 5. **Event-Driven Architecture**
- Real-time broadcasting with Mutiny
- SSE for kitchen updates
- Decoupled components

### 6. **State Machine Pattern**
- `OrderStatus.canTransitTo()` validates transitions
- Prevents invalid state changes

---

## Summary

### Strengths
- Clear modular architecture
- Maintainable layered design
- Real-time communication with SSE
- Strong typing with enums
- Solid transaction management
- Standard validation and error handling

### Areas for Enhancement
- Rating module not complete
- Manager features not implemented
- More unit tests needed
- Potential query optimization (N+1 problem)
- Security not fully configured

---

**Version**: 1.0-SNAPSHOT  
**Last Updated**: 2025-12-06  
**Framework**: Quarkus 3.29.2  
**Java Version**: 21
