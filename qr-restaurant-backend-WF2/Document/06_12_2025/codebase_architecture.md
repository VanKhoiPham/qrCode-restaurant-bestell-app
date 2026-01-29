# Tài liệu Kiến trúc QR Restaurant Backend

## Tổng quan dự án

**QR Restaurant Backend** là một ứng dụng backend cho hệ thống nhà hàng QR-based, được xây dựng bằng **Quarkus Framework** (phiên bản 3.29.2) với Java 21.

### Mục đích chính
- Quản lý bàn (Table Management)
- Quản lý phiên khách (Guest Session Management)
- Quản lý thực đơn (Menu Management)
- Quản lý đơn hàng (Order Management)
- Quản lý thanh toán (Payment & Billing Management)
- Giao tiếp thời gian thực với bếp (Kitchen Real-time Communication)

---

## Tech Stack

### Framework & Core Technologies
- **Quarkus 3.29.2**: Supersonic Subatomic Java Framework
- **Java 21**: JDK version
- **Maven**: Build tool & dependency management
- **PostgreSQL**: Production database
- **H2**: In-memory database cho development/testing

### Dependencies chính

#### Persistence & Database
- `quarkus-hibernate-orm-panache`: ORM với Active Record pattern
- `quarkus-jdbc-postgresql`: PostgreSQL driver
- `quarkus-jdbc-h2`: H2 database driver
- `quarkus-flyway`: Database migration tool

#### Web & REST
- `quarkus-rest-jackson`: REST API với Jackson serialization
- `quarkus-websockets`: WebSocket support
- `quarkus-vertx`: Reactive programming với Vert.x
- `quarkus-smallrye-openapi`: OpenAPI/Swagger documentation
- `quarkus-swagger-ui`: Swagger UI interface

#### Security
- `quarkus-security`: Core security features
- `quarkus-elytron-security-properties-file`: File-based security

#### Validation & Utilities
- `quarkus-hibernate-validator`: Bean validation
- `quarkus-arc`: CDI (Dependency Injection)

#### Testing
- `quarkus-junit5`: JUnit 5 testing support
- `rest-assured`: REST API testing

---

## Cấu trúc thư mục dự án

```
qr-restaurant-backend-antigravity/
│
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── common/               # Shared domain models & enums
│   │   │   ├── dto/                  # Data Transfer Objects (legacy)
│   │   │   ├── exception/            # Global exception handling
│   │   │   ├── guestsession/         # Guest session module
│   │   │   ├── menu/                 # Menu management module
│   │   │   ├── order/                # Order management module
│   │   │   ├── payment/              # Payment & billing module
│   │   │   ├── table/                # Table management module
│   │   │   ├── rating/               # Rating service (placeholder)
│   │   │   ├── DataSeeder.java       # Initial data seeding
│   │   │   ├── ExampleResource.java  # Example endpoint
│   │   │   └── StartWebSocket.java   # WebSocket starter
│   │   │
│   │   ├── resources/
│   │   │   ├── application.properties  # Configuration
│   │   │   ├── import.sql             # SQL seed data
│   │   │   └── db/migration/          # Flyway migrations
│   │   │
│   │   └── docker/                    # Docker configuration
│   │
│   └── test/                          # Test files
│
├── pom.xml                            # Maven configuration
├── README.md                          # Project documentation
└── Document/                          # Project documents
```

---

## Kiến trúc phân tầng (Layered Architecture)

Mỗi module tuân theo pattern **4-layer architecture**:

```
┌─────────────────────────────┐
│   REST Layer (rest/)        │  ← HTTP Endpoints, DTOs, Resources
├─────────────────────────────┤
│   Service Layer (service/)  │  ← Business Logic
├─────────────────────────────┤
│   Repository Layer          │  ← Data Access (Panache)
│   (repository/)             │
├─────────────────────────────┤
│   Model Layer (model/)      │  ← JPA Entities
└─────────────────────────────┘
```

### Giải thích các tầng

#### 1. **Model Layer** (`model/`)
- Định nghĩa các JPA entities
- Extend `PanacheEntity` để có ID tự động và các phương thức CRUD cơ bản
- Chứa các relationships (OneToMany, ManyToOne, etc.)

#### 2. **Repository Layer** (`repository/`)
- Extend `PanacheRepository<Entity>`
- Chứa custom queries phức tạp
- Data access abstraction

#### 3. **Service Layer** (`service/`)
- Business logic
- Transaction management (`@Transactional`)
- Orchestration giữa nhiều repositories

#### 4. **REST Layer** (`rest/`)
- REST endpoints (`@Path`, `@GET`, `@POST`, etc.)
- Request/Response DTOs
- Input validation (`@Valid`)
- HTTP status codes & error handling

---

## Chi tiết các Module

### 1. **Common Module** (`com.example.common`)

Chứa các domain models và enums được share giữa các modules.

#### Domain Enums
```
common/domain/
├── OrderStatus.java       # NEW, IN_PROGRESS, READY, DONE, PAID, CANCELED
├── BillStatus.java        # OPEN, PARTIALLY_PAID, PAID, CANCELED
├── PaymentStatus.java     # PENDING, COMPLETED, FAILED, REFUNDED
└── PaymentMethod.java     # CASH, CARD, E_WALLET
```

**OrderStatus** có phương thức `canTransitTo()` để validate state transitions:
- `NEW` → `IN_PROGRESS` hoặc `CANCELED`
- `IN_PROGRESS` → `READY`, `DONE`, hoặc `CANCELED`
- `READY` → `DONE` hoặc `CANCELED`
- `DONE` → `PAID`

---

### 2. **Table Module** (`com.example.table`)

Quản lý thông tin các bàn trong nhà hàng.

#### Structure
```
table/
├── model/Table.java              # Entity
├── repository/TableRepository.java
├── service/TableService.java
└── rest/
    ├── TableResource.java        # REST endpoints
    └── TableResponse.java        # DTO
```

#### Key Features
- **Model**: `Table` entity với `code` (unique), `name`
- **Repository**: Custom query `findByCode(String code)`
- **Service**: Business logic cho table operations
- **API Endpoints**:
  - `GET /api/tables` - Lấy danh sách tất cả bàn
  - `GET /api/tables/{code}` - Lấy thông tin bàn theo code

---

### 3. **Guest Session Module** (`com.example.guestsession`)

Quản lý phiên làm việc của từng khách tại bàn.

#### Structure
```
guestsession/
├── model/GuestSession.java
├── repository/GuestSessionRepository.java
├── service/GuestSessionService.java
└── rest/
    ├── GuestSessionResource.java
    ├── CreateGuestSessionRequest.java
    └── GuestSessionResponse.java
```

#### Key Features
- **Model**: 
  - Mỗi guest có một session liên kết với Table
  - Có trường `nickname` (tên hiển thị)
  - Trường `active` (boolean) để đánh dấu session còn hoạt động
  
- **Service**:
  - `listActiveByTableCode()`: Lấy danh sách guest đang active tại bàn
  - `createForTable()`: Tạo session mới cho guest
  - `close()`: Đóng session

- **API Endpoints**:
  - `POST /api/guest-sessions` - Tạo session mới
  - `GET /api/guest-sessions/table/{code}` - Lấy sessions theo bàn
  - `POST /api/guest-sessions/{id}/close` - Đóng session

---

### 4. **Menu Module** (`com.example.menu`)

Quản lý thực đơn (menu items).

#### Structure
```
menu/
├── model/MenuItem.java
├── repository/MenuItemRepository.java
├── service/MenuService.java
└── rest/
    ├── MenuResource.java
    └── MenuItemResponse.java
```

#### Key Features
- **Model**:
  - `name`: Tên món ăn
  - `price`: Giá (BigDecimal)
  - `active`: Trạng thái còn phục vụ hay không

- **Repository**:
  - `listActive()`: Lấy danh sách món còn active

- **Service**:
  - `listActive()`: Business logic để lấy menu

- **API Endpoints**:
  - `GET /api/menu` - Lấy danh sách menu items đang active

---

### 5. **Order Module** (`com.example.order`)

Module phức tạp nhất, quản lý đơn hàng và giao tiếp với bếp.

#### Structure
```
order/
├── model/OrderItem.java
├── repository/OrderItemRepository.java
├── service/OrderService.java
├── logic/KitchenOrderItemBroadcaster.java  # Real-time broadcasting
└── rest/
    ├── OrderResource.java
    ├── CreateOrderRequest.java
    ├── UpdateOrderStatusRequest.java
    ├── OrderItemResponse.java
    ├── KitchenOrderItemEvent.java          # SSE event DTO
    └── KitchenOrderItemSseResource.java    # SSE endpoint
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
**Phương thức chính**:
1. `placeOrders()`: Tạo nhiều order items cùng lúc
   - Validate guest session
   - Validate menu items
   - Persist orders
   - Broadcast events đến bếp qua SSE
   
2. `listBySession()`: Lấy orders của một guest session
3. `listForKitchen()`: Lấy orders theo status (cho màn hình bếp)
4. `updateStatus()`: Cập nhật trạng thái order
   - Validate state transition qua `OrderStatus.canTransitTo()`
   - Broadcast event

##### Real-time Communication: KitchenOrderItemBroadcaster
- Sử dụng **Mutiny BroadcastProcessor**
- Publish events khi có order mới hoặc status thay đổi
- Stream events đến các clients qua SSE

##### API Endpoints
- `POST /api/orders` - Tạo đơn hàng mới
- `GET /api/orders/session/{guestSessionId}` - Lấy orders theo session
- `GET /api/orders/kitchen?status=NEW` - Lấy orders cho bếp
- `PATCH /api/orders/{id}/status` - Cập nhật trạng thái order
- `GET /api/orders/kitchen/stream` - **SSE endpoint** cho real-time updates

---

### 6. **Payment Module** (`com.example.payment`)

Quản lý billing và payment.

#### Structure
```
payment/
├── model/
│   ├── Bill.java
│   ├── BillItem.java
│   └── Payment.java
├── repository/
│   ├── BillRepository.java
│   ├── BillItemRepository.java
│   └── PaymentRepository.java
├── service/BillingService.java
└── rest/
    ├── BillResource.java
    ├── PaymentResource.java
    ├── CreateBillRequest.java
    ├── AddBillItemRequest.java
    └── RegisterPaymentRequest.java
```

#### Key Features

##### Models

**Bill**:
```java
- table: ManyToOne (required)
- guestSession: ManyToOne (optional, null = bill cho cả bàn)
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

**Phương thức chính**:

1. `createBill(tableId, guestSessionId, note)`:
   - Nếu `guestSessionId == null`: Tạo bill cho cả bàn
   - Nếu `guestSessionId != null`: Tạo bill cho một guest
   - Tự động convert tất cả `OrderItem` thành `BillItem`
   - Tính toán `subtotal` và `totalAmount`

2. `addItemToBill()`: Thêm item vào bill đã tồn tại

3. `registerPayment()`:
   - Tạo payment record
   - Cập nhật status của bill (OPEN → PARTIALLY_PAID → PAID)
   - Auto-close bill nếu đã thanh toán đủ

4. `closeBill()`: Đóng bill

5. **Private methods**:
   - `recalcBillTotals()`: Tính lại tổng tiền từ database
   - `updateBillStatusFromPayments()`: Update bill status dựa trên tổng payments

##### API Endpoints

**Bill**:
- `POST /api/bills` - Tạo bill mới
- `GET /api/bills/{id}` - Lấy thông tin bill
- `POST /api/bills/{id}/items` - Thêm item vào bill

**Payment**:
- `POST /api/payments` - Đăng ký payment mới
- `GET /api/bills/{billId}/payments` - Lấy payments của bill

---

### 7. **Rating Module** (`com.example.rating`)

Module placeholder cho tính năng đánh giá (chưa implement đầy đủ).

---

## Data Flow & Interaction Patterns

### 1. Luồng đặt món (Order Flow)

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

### 2. Luồng cập nhật trạng thái order (Kitchen Update Flow)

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

### 3. Luồng thanh toán (Payment Flow)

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
    Note over BillingService: Auto-update: OPEN → PARTIALLY_PAID → PAID
```

---

## WebSocket & SSE Implementation

### Server-Sent Events (SSE) cho Kitchen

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
- Sử dụng `BroadcastProcessor<KitchenOrderItemEvent>` từ Mutiny
- `publish()`: Gửi event đến tất cả subscribers
- `stream()`: Trả về `Multi<Event>` để SSE subscribe

**Event Types**:
- `NEW_ITEM`: Khi có order mới
- `STATUS_CHANGED`: Khi status của order thay đổi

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

Tự động chạy khi app start (`@Observes StartupEvent`):
- Tạo 2 bàn mẫu (T1, T2)
- Tạo 4 menu items mẫu:
  - Trà đào cam sả (45.000 VND)
  - Cà phê sữa đá (30.000 VND)
  - Macha Latte (50.000 VND)
  - Trà sữa trân châu đường đen (55.000 VND)

---

## Security

- File-based security với `quarkus-elytron-security-properties-file`
- Configuration trong `application.properties`
- Ready for role-based access control (RBAC) cho Manager/Kitchen/Guest

---

## API Documentation

### Swagger UI

Truy cập: `http://localhost:8080/q/swagger-ui/`

Tự động generate từ OpenAPI annotations.

### Dev UI

Quarkus Dev UI: `http://localhost:8080/q/dev/`

---

## Testing

- **Framework**: JUnit 5
- **REST Testing**: REST Assured
- Test files trong `src/test/`

---

## Deployment & Running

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
Docker configuration trong `src/main/docker/`

---

## Patterns & Best Practices

### 1. **Active Record Pattern**
- Tất cả entities extend `PanacheEntity`
- Built-in CRUD methods: `persist()`, `findById()`, `listAll()`, etc.

### 2. **Repository Pattern**
- Custom repositories extend `PanacheRepository<T>`
- Encapsulate complex queries

### 3. **Service Layer**
- Business logic separation
- Transaction boundaries (`@Transactional`)
- Orchestration layer

### 4. **DTO Pattern**
- Request DTOs cho input validation
- Response DTOs cho API responses
- Separation of concerns

### 5. **Event-Driven Architecture**
- Real-time broadcasting với Mutiny
- SSE cho kitchen updates
- Decoupled components

### 6. **State Machine Pattern**
- `OrderStatus.canTransitTo()` validates transitions
- Prevents invalid state changes

---

## Tổng kết

### Strengths
✅ Modular architecture rõ ràng  
✅ Layered design dễ maintain  
✅ Real-time communication với SSE  
✅ Strong typing với enums  
✅ Transaction management tốt  
✅ Validation & error handling chuẩn  

### Areas for Enhancement
⚠️ Rating module chưa hoàn thiện  
⚠️ Manager features chưa implement  
⚠️ Cần thêm unit tests  
⚠️ Có thể optimize queries (N+1 problem)  
⚠️ Security chưa được configure đầy đủ  

---

**Version**: 1.0-SNAPSHOT  
**Ngày cập nhật**: 2025-12-06  
**Framework**: Quarkus 3.29.2  
**Java Version**: 21
