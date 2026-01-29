# Test Summary - 20/12/2025

## Overview
Comprehensive unit and component tests have been implemented for the core services of the QR Restaurant Backend.

## Tested Services
1.  **OrderService (`OrderServiceTest`)**
    -   Placing orders (single and batch).
    -   Status updates (transitions, invalid states).
    -   Auto-billing integration (adding to bill when DONE).
    -   Kitchen event broadcasting using Mockito.

2.  **BillingService (`BillingServiceTest`)**
    -   Bill creation (Table and Guest Session).
    -   Item addition and total recalculation.
    -   Payment processing and status updates.

3.  **MenuService (`MenuServiceTest`)**
    -   CRUD operations backed by H2 in-memory database.
    -   Filtering (Active/Inactive, Categories).
    -   Status toggling.

4.  **GuestSessionService (`GuestSessionServiceTest`)**
    -   Session creation with nickname generation.
    -   Listing active sessions by table.
    -   Closing sessions.

5.  **StaffService (`StaffServiceTest`)**
    -   Staff creation with password hashing (Bcrypt).
    -   Duplicate username/email checks.
    -   Password verification logic.

6.  **RevenueReportService (`RevenueReportServiceTest`)**
    -   Revenue aggregation (Total, Average Bill).
    -   Breakdowns by Category and Payment Method.
    -   Integration with H2 database for query verification.

## Coverage Report
The full code coverage report (JaCoCo) is available in the `coverage` directory.
Open `coverage/index.html` to view detailed metrics.

## Tools & Technologies
-   **JUnit 5**: Test runner.
-   **Mockito**: Mocking dependencies (Repositories, Other Services).
-   **H2 Database**: In-memory database for component testing (`MenuService`, `RevenueReportService`).
-   **Quarkus Test**: Integration with Quarkus runtime context.
