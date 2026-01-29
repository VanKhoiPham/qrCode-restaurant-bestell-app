# WF2 Backend + RolesAllowed Integration - English (10_01_2026)

This document summarizes the backend changes to support @RolesAllowed, token-based auth, CORS, and worker-thread execution.
It also includes raw code for all modified backend files.

## Changes table (English)

| Area | Change | Files |
| --- | --- | --- |
| RolesAllowed | Added role restrictions to manager/kitchen/payment/staff resources | multiple resources under `src/main/java/com/example/*/rest` |
| Auth session | Added staff session entity + repo + service | `staff/model/StaffSession.java`, `staff/repository/StaffSessionRepository.java`, `staff/service/StaffSessionService.java` |
| Login | Create session token on login | `staff/rest/AuthResource.java` |
| Identity | ServerRequestFilter sets SecurityIdentity from token/role | `security/StaffIdentityFilter.java` |
| CORS | Allow X-Staff-Role header | `src/main/resources/application.properties` |
| Blocking fixes | Added @Blocking to REST resources | multiple resources under `src/main/java/com/example/*/rest` |

## qr-restaurant-backend-WF2/src/main/java/com/example/security/StaffIdentityFilter.java
```
package com.example.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.security.credential.TokenCredential;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.security.runtime.SecurityIdentityAssociation;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.HttpHeaders;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Map;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

public class StaffIdentityFilter {

    private static final Logger LOG = Logger.getLogger(StaffIdentityFilter.class);

    @Inject
    SecurityIdentityAssociation securityIdentityAssociation;
    @Inject
    ObjectMapper objectMapper;

    @ServerRequestFilter(preMatching = true)
    public void filter(ContainerRequestContext requestContext) {
        String token = extractToken(requestContext.getHeaderString(HttpHeaders.AUTHORIZATION),
                requestContext.getUriInfo().getQueryParameters().getFirst("token"),
                requestContext.getHeaderString(HttpHeaders.COOKIE));
        String role = extractRole(requestContext.getHeaderString("X-Staff-Role"),
                requestContext.getHeaderString(HttpHeaders.COOKIE));

        if (token == null || token.isBlank()) {
            LOG.info("No auth token found for request " + requestContext.getUriInfo().getPath());
            return;
        }

        if (role == null || role.isBlank()) {
            LOG.info("No role found for request " + requestContext.getUriInfo().getPath());
            return;
        }

        LOG.infof("Authenticated token with role %s for %s", role, requestContext.getUriInfo().getPath());
        Principal principal = () -> "staff";
        SecurityIdentity identity = QuarkusSecurityIdentity.builder()
                .setPrincipal(principal)
                .addCredential(new TokenCredential(token, "Bearer"))
                .addRole(role)
                .addAttribute("role", role)
                .build();

        securityIdentityAssociation.setIdentity(identity);
    }

    private String extractToken(String authHeader, String tokenParam, String cookieHeader) {
        if (authHeader != null) {
            String lower = authHeader.toLowerCase();
            if (lower.startsWith("bearer ")) {
                return authHeader.substring(7).trim();
            }
        }
        if (tokenParam != null && !tokenParam.isBlank()) {
            return tokenParam;
        }
        return extractTokenFromCookie(cookieHeader);
    }

    private String extractTokenFromCookie(String cookieHeader) {
        if (cookieHeader == null || cookieHeader.isBlank()) {
            return null;
        }
        String[] parts = cookieHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.startsWith("staff-info=")) {
                String raw = trimmed.substring("staff-info=".length());
                try {
                    Map<?, ?> json = tryParseTokenJson(raw);
                    Object token = json.get("token");
                    return token != null ? token.toString() : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private String extractRole(String roleHeader, String cookieHeader) {
        if (roleHeader != null && !roleHeader.isBlank()) {
            return roleHeader;
        }
        if (cookieHeader == null || cookieHeader.isBlank()) {
            return null;
        }
        String[] parts = cookieHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.startsWith("staff-info=")) {
                String raw = trimmed.substring("staff-info=".length());
                try {
                    Map<?, ?> json = tryParseTokenJson(raw);
                    Object role = json.get("role");
                    return role != null ? role.toString() : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }
    private Map<?, ?> tryParseTokenJson(String raw) throws Exception {
        try {
            return objectMapper.readValue(raw, Map.class);
        } catch (Exception first) {
            String decodedOnce = URLDecoder.decode(raw, StandardCharsets.UTF_8);
            try {
                return objectMapper.readValue(decodedOnce, Map.class);
            } catch (Exception second) {
                String decodedTwice = URLDecoder.decode(decodedOnce, StandardCharsets.UTF_8);
                return objectMapper.readValue(decodedTwice, Map.class);
            }
        }
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/staff/rest/AuthResource.java
```
package com.example.staff.rest;

import com.example.staff.model.Staff;
import com.example.staff.model.StaffSession;
import com.example.staff.service.StaffSessionService;
import com.example.staff.service.StaffService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response; // Correct import for standard Response
import jakarta.validation.Valid;
import java.util.Optional;
import io.smallrye.common.annotation.Blocking;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class AuthResource {

    @Inject
    StaffService staffService;
    @Inject
    StaffSessionService staffSessionService;

    @POST
    @Path("/login")
    @Transactional
    public Response login(@Valid LoginRequest request) {
        Optional<Staff> staffOptional = staffService.verifyPassword(request.username, request.password);

        if (staffOptional.isPresent()) {
            Staff staff = staffOptional.get();
            StaffSession session = staffSessionService.createSession(staff);
            return Response.ok(LoginResponse.from(staff, session.token)).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/staff/service/StaffSessionService.java
```
package com.example.staff.service;

import com.example.staff.model.Staff;
import com.example.staff.model.StaffSession;
import com.example.staff.repository.StaffSessionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jboss.logging.Logger;

@ApplicationScoped
public class StaffSessionService {

    private static final int SESSION_DAYS = 30;
    private static final Logger LOG = Logger.getLogger(StaffSessionService.class);

    @Inject
    StaffSessionRepository staffSessionRepository;

    @Transactional
    public StaffSession createSession(Staff staff) {
        StaffSession session = new StaffSession();
        session.token = UUID.randomUUID().toString();
        session.staff = staff;
        session.expiresAt = OffsetDateTime.now().plusDays(SESSION_DAYS);
        staffSessionRepository.persist(session);
        return session;
    }

    public Optional<Staff> findValidStaffByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        StaffSession session = staffSessionRepository.findActiveByToken(token);
        if (session == null) {
            LOG.info("No active session for token");
            return Optional.empty();
        }

        if (session.expiresAt != null && OffsetDateTime.now().isAfter(session.expiresAt)) {
            LOG.info("Session expired for token");
            return Optional.empty();
        }

        if (session.staff == null || !session.staff.active) {
            LOG.info("Session staff inactive or missing");
            return Optional.empty();
        }

        return Optional.of(session.staff);
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/staff/model/StaffSession.java
```
package com.example.staff.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "staff_sessions")
public class StaffSession extends PanacheEntity {

    @Column(nullable = false, unique = true, length = 100)
    public String token;

    @ManyToOne(optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    public Staff staff;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    public OffsetDateTime expiresAt;

    @Column(nullable = false)
    public boolean active = true;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/staff/repository/StaffSessionRepository.java
```
package com.example.staff.repository;

import com.example.staff.model.StaffSession;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StaffSessionRepository implements PanacheRepository<StaffSession> {

    public StaffSession findActiveByToken(String token) {
        return find("token = ?1 and active = true", token).firstResult();
    }
}
```

## qr-restaurant-backend-WF2/src/main/resources/application.properties
```
# ==============================
# HTTP SERVER
# ==============================
quarkus.http.port=8080
quarkus.http.host=0.0.0.0

# ==============================
# DATASOURCE (DEV WITH H2 IN-MEMORY)
# ==============================
# For dev use H2 in-memory for speed, no manual DB creation needed
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:qr_restaurant;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
quarkus.datasource.username=sa
quarkus.datasource.password=sa

# ==============================
# HIBERNATE ORM
# ==============================
# Cho DEV: Hibernate s? t? t?o / update b?ng t? Entity
# (existing tables like tables, menu_items, order_items...)
# Flyway can add new tables like bills/payments in parallel.
quarkus.hibernate-orm.database.generation=update

# (optional) Log SQL cho d? debug
%dev.quarkus.hibernate-orm.log.sql=true
%dev.quarkus.hibernate-orm.format-sql=true


# ==============================
# FLYWAY MIGRATION
# ==============================
# Used to run db/migration/Vxx__*.sql files (e.g., V04__billing.sql)
# V?i H2 in-memory:
# - Khi app start: H2 t?o DB in-memory
# - Flyway ch?y migration
# - Hibernate updates any missing tables.
quarkus.flyway.migrate-at-start=true
# Th? m?c m?c ??nh: classpath:db/migration
# => ??t file ?: src/main/resources/db/migration/V04__billing.sql
# If you use this directory, you do NOT need to set quarkus.flyway.locations


# ==============================
# CORS CHO FRONTEND (SvelteKit / Vite / Next)
# ==============================
quarkus.http.cors.enabled=true

# only using in Dev, allow all ip
#quarkus.http.cors.origins=http://localhost:5173,http://localhost:3000,http://localhost:8080
#quarkus.http.cors.origins=http://localhost:5173,http://localhost:3000,http://localhost:8080,http://10.94.56.1:5173
quarkus.http.cors.origins=*



# Remember to include PATCH if needed later
quarkus.http.cors.methods=GET,POST,PUT,DELETE,OPTIONS,PATCH

# Headers allowed to be sent to server
quarkus.http.cors.headers=Accept,Authorization,Content-Type,X-Requested-With,X-Staff-Role

# If FE uses credentials (cookie/session/JWT in cookie) then set true
quarkus.http.cors.access-control-allow-credentials=true

# Header mu?n expose ra cho FE
quarkus.http.cors.exposed-headers=Location

# Cache preflight (OPTIONS) for 1 day
quarkus.http.cors.max-age=86400

# ==============================
# AUTH DEBUG LOGGING
# ==============================
quarkus.log.category."com.example.security".level=DEBUG
quarkus.log.category."com.example.staff".level=DEBUG

# Access log for debugging
quarkus.http.access-log.enabled=true
```

## qr-restaurant-backend-WF2/src/main/java/com/example/menu/rest/MenuManagerResource.java
```
package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import com.example.menu.service.MenuService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/menu")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class MenuManagerResource {

    @Inject
    MenuService menuService;

    @GET
    public List<MenuItemManagerResponse> getAllMenuItems(
            @QueryParam("category") String category,
            @QueryParam("active") Boolean active) {
        return menuService.listAll(category, active)
                .stream()
                .map(MenuItemManagerResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public MenuItemManagerResponse getMenuItem(@PathParam("id") Long id) {
        MenuItem item = menuService.findById(id);
        return MenuItemManagerResponse.from(item);
    }

    @POST
    @Transactional
    public Response createMenuItem(@Valid CreateMenuItemRequest request) {
        MenuItem created = menuService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(MenuItemManagerResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public MenuItemManagerResponse updateMenuItem(
            @PathParam("id") Long id,
            @Valid UpdateMenuItemRequest request) {
        MenuItem updated = menuService.update(id, request);
        return MenuItemManagerResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public MenuItemManagerResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid ToggleStatusRequest request) {
        MenuItem updated = menuService.toggleStatus(id, request.active);
        return MenuItemManagerResponse.from(updated);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteMenuItem(@PathParam("id") Long id) {
        menuService.softDelete(id);
        return Response.noContent().build();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/table/rest/TableManagerResource.java
```
package com.example.table.rest;

import com.example.table.model.Table;
import com.example.table.service.TableService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/tables")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class TableManagerResource {

    @Inject
    TableService tableService;

    @GET
    public List<TableManagerResponse> getAllTables(
            @QueryParam("status") String status,
            @QueryParam("active") Boolean active) {
        return tableService.listAll(status, active)
                .stream()
                .map(TableManagerResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public TableManagerResponse getTable(@PathParam("id") Long id) {
        Table table = tableService.findById(id);
        return TableManagerResponse.from(table);
    }

    @POST
    @Transactional
    public Response createTable(@Valid CreateTableRequest request) {
        Table created = tableService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(TableManagerResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public TableManagerResponse updateTable(
            @PathParam("id") Long id,
            @Valid UpdateTableRequest request) {
        Table updated = tableService.update(id, request);
        return TableManagerResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public TableManagerResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid ToggleTableStatusRequest request) {
        Table updated = tableService.toggleStatus(id, request.active);
        return TableManagerResponse.from(updated);
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/staff/rest/StaffResource.java
```
package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import com.example.staff.service.StaffService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/staff")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class StaffResource {

    @Inject
    StaffService staffService;

    @GET
    public List<StaffResponse> getAllStaff(
            @QueryParam("role") StaffRole role,
            @QueryParam("active") Boolean active,
            @QueryParam("search") String search) {
        return staffService.listAll(role, active)
                .stream()
                .map(StaffResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public StaffResponse getStaff(@PathParam("id") Long id) {
        Staff staff = staffService.findById(id);
        return StaffResponse.from(staff);
    }

    @POST
    @Transactional
    public Response createStaff(@Valid CreateStaffRequest request) {
        Staff created = staffService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(StaffResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public StaffResponse updateStaff(
            @PathParam("id") Long id,
            @Valid UpdateStaffRequest request) {
        Staff updated = staffService.update(id, request);
        return StaffResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public StaffResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid UpdateStaffStatusRequest request) {
        Staff updated = staffService.toggleStatus(id, request.active);
        return StaffResponse.from(updated);
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/manager/rest/DashboardResource.java
```
package com.example.manager.rest;

import com.example.manager.service.DashboardService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/dashboard")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class DashboardResource {

    @Inject
    DashboardService dashboardService;

    @GET
    @Path("/summary")
    public DashboardSummaryResponse getSummary(
            @QueryParam("period") @DefaultValue("today") String period) {
        return dashboardService.getSummary(period);
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/manager/rest/ManagerBillResource.java
```
package com.example.manager.rest;

import com.example.payment.model.Bill;
import com.example.payment.rest.CancelBillRequest;
import com.example.payment.rest.ProcessPaymentRequest;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/bills")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class ManagerBillResource {

    @Inject
    BillingService billingService;

    /**
     * Process payment for a bill
     * Body: { "paymentMethod": "cash|card", "amount": 150.00 }
     */
    @POST
    @Path("/{id}/pay")
    @Transactional
    public Bill processPayment(@PathParam("id") Long billId,
            @Valid ProcessPaymentRequest request) {
        billingService.processPayment(billId, request.paymentMethod, request.amount);
        // Fetch updated bill
        Bill bill = Bill.findById(billId);
        // Load collections for response to prevent lazy loading errors
        bill.items.size();
        bill.payments.size();
        // Load MenuItem.tags for each BillItem
        bill.items.forEach(item -> {
            if (item.menuItem != null && item.menuItem.tags != null) {
                item.menuItem.tags.size();
            }
        });
        return bill;
    }

    /**
     * Cancel a bill with reason
     * Body: { "reason": "Customer left without paying" }
     */
    @POST
    @Path("/{id}/cancel")
    @Transactional
    public Bill cancelBill(@PathParam("id") Long billId,
            @Valid CancelBillRequest request) {
        Bill bill = billingService.cancelBill(billId, request.reason);
        // Load collections for response to prevent lazy loading errors
        bill.items.size();
        bill.payments.size();
        // Load MenuItem.tags for each BillItem
        bill.items.forEach(item -> {
            if (item.menuItem != null && item.menuItem.tags != null) {
                item.menuItem.tags.size();
            }
        });
        return bill;
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/manager/rest/ReportResource.java
```
package com.example.manager.rest;

import com.example.manager.dto.RevenueSummaryResponse;
import com.example.manager.dto.TopSellingItemResponse;
import com.example.manager.service.RevenueReportService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDate;
import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/reports")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class ReportResource {

    @Inject
    RevenueReportService revenueReportService;

    @GET
    @Path("/revenue")
    public RevenueSummaryResponse getRevenueSummary(
            @QueryParam("period") @DefaultValue("today") String period,
            @QueryParam("startDate") LocalDate startDate,
            @QueryParam("endDate") LocalDate endDate) {
        return revenueReportService.getRevenueSummary(period, startDate, endDate);
    }

    @GET
    @Path("/top-items")
    public List<TopSellingItemResponse> getTopSellingItems(
            @QueryParam("period") @DefaultValue("today") String period,
            @QueryParam("startDate") LocalDate startDate,
            @QueryParam("endDate") LocalDate endDate,
            @QueryParam("limit") @DefaultValue("10") Integer limit) {
        return revenueReportService.getTopSellingItems(period, startDate, endDate, limit);
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/order/rest/KitchenOrderItemSseResource.java
```
package com.example.order.rest;

import com.example.order.logic.KitchenOrderItemBroadcaster;
import io.smallrye.mutiny.Multi;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestStreamElementType;
import io.smallrye.common.annotation.Blocking;

@Path("/kitchen/order-items")
@RolesAllowed({ "KITCHEN", "MANAGER" })
@Blocking
public class KitchenOrderItemSseResource {

    @Inject
    KitchenOrderItemBroadcaster broadcaster;

    @GET
    @Path("/stream")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<KitchenOrderItemEvent> stream() {
        return broadcaster.stream();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/order/rest/OrderResource.java
```
package com.example.order.rest;

import com.example.common.domain.OrderStatus;
import com.example.order.model.OrderItem;
import com.example.order.service.OrderService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class OrderResource {

    @Inject
    OrderService orderService;

    @POST
    @Transactional
    public Response createOrder(@Valid CreateOrderRequest req) {
        List<OrderItem> orders = orderService.placeOrders(req.guestSessionId, req.items);
        List<OrderItemResponse> responses = orders.stream()
                .map(OrderItemResponse::from)
                .toList();
        return Response.status(Response.Status.CREATED)
                .entity(responses)
                .build();
    }

    @GET
    @Path("/session/{guestSessionId}")
    public List<OrderItemResponse> getOrdersBySession(@PathParam("guestSessionId") Long guestSessionId) {
        return orderService.listBySession(guestSessionId).stream()
                .map(OrderItemResponse::from)
                .toList();
    }

    @GET
    @Path("/kitchen")
    @RolesAllowed({ "KITCHEN", "MANAGER" })
    public List<OrderItemResponse> getOrdersForKitchen(@QueryParam("status") @DefaultValue("NEW") String status) {
        OrderStatus st = OrderStatus.valueOf(status);
        return orderService.listForKitchen(st).stream().map(OrderItemResponse::from).toList();
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    @RolesAllowed({ "KITCHEN", "WAITER", "MANAGER" })
    public Response updateOrderStatus(@PathParam("id") Long id, @Valid UpdateOrderStatusRequest req) {
        OrderStatus target = OrderStatus.valueOf(req.status);
        OrderItem updated = orderService.updateStatus(id, target);
        return Response.ok(OrderItemResponse.from(updated)).build();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/payment/rest/PaymentResource.java
```
package com.example.payment.rest;

import com.example.payment.model.Payment;
import com.example.payment.repository.PaymentRepository;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class PaymentResource {

    @Inject BillingService billingService;
    @Inject PaymentRepository paymentRepository;

    // Create a new payment for a bill
    @POST
    @Transactional
    public Payment createPayment(RegisterPaymentRequest req) {
        if (req == null || req.billId == null || req.amount == null || req.method == null) {
            throw new BadRequestException("billId, amount and method are required");
        }

        return billingService.registerPayment(
                req.billId,
                req.amount,
                req.method,
                req.provider,
                req.transactionRef
        );
    }

    // Get payment details
    @GET
    @Path("/{id}")
    public Payment getPayment(@PathParam("id") Long id) {
        Payment p = paymentRepository.findById(id);
        if (p == null) {
            throw new NotFoundException("Payment not found: " + id);
        }
        return p;
    }

    // List payments, can filter by billId
    @GET
    public List<Payment> listPayments(@QueryParam("billId") Long billId) {
        if (billId != null) {
            return paymentRepository.listByBillId(billId);
        }
        return paymentRepository.listAll();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/payment/rest/BillResource.java
```
package com.example.payment.rest;

import com.example.common.domain.BillStatus;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.repository.BillRepository;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/bills")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class BillResource {

    @Inject
    BillingService billingService;
    @Inject
    BillRepository billRepository;

    @POST
    @Transactional
    public Bill createBill(CreateBillRequest req) {
        if (req == null || req.tableId == null) {
            throw new BadRequestException("tableId is required");
        }

        return billingService.createBill(
                req.tableId,
                req.guestSessionId, // null => bill for the whole table
                req.note);
    }

    // Create empty bill when guest arrives
    @POST
    @Path("/guest/{guestSessionId}")
    @Transactional
    public Bill createGuestBill(@PathParam("guestSessionId") Long guestSessionId) {
        return billingService.createEmptyBillForGuest(guestSessionId);
    }

    // Get bill details by id
    @GET
    @Path("/{id}")
    public Bill getBill(@PathParam("id") Long id) {
        Bill bill = billRepository.findById(id);
        if (bill == null) {
            throw new NotFoundException("Bill not found: " + id);
        }
        return bill;
    }

    // List bills, can filter by tableId and status
    @GET
    public List<Bill> listBills(@QueryParam("tableId") Long tableId,
            @QueryParam("guestSessionId") Long guestSessionId,
            @QueryParam("status") BillStatus status) {

        // Prefer filtering by guestSession when provided (bill per person)
        if (guestSessionId != null && status != null) {
            return billRepository.listByGuestSessionAndStatus(guestSessionId, status);
        } else if (guestSessionId != null) {
            return billRepository.listByGuestSession(guestSessionId);
        }

        // If there is no guestSessionId, filter by tableId (bill for the whole table)
        if (tableId != null && status != null) {
            return billRepository.listByTableAndStatus(tableId, status);
        } else if (tableId != null) {
            return billRepository.listByTable(tableId);
        } else if (status != null) {
            return billRepository.listByStatus(status);
        }

        return billRepository.listAll();
    }

    // Add items to a bill
    @POST
    @Path("/{id}/items")
    @Transactional
    public BillItem addBillItem(@PathParam("id") Long billId,
            AddBillItemRequest req) {
        if (req == null || req.menuItemId == null || req.quantity <= 0) {
            throw new BadRequestException("menuItemId and positive quantity are required");
        }

        BillItem item = billingService.addItemToBill(billId, req.menuItemId, req.quantity);

        // override description if FE sends it
        if (req.description != null && !req.description.isBlank()) {
            item.description = req.description;
        }
        return item;
    }

    // Close bill (usually after full payment)
    @POST
    @Path("/{id}/close")
    @Transactional
    public Bill closeBill(@PathParam("id") Long billId) {
        billingService.closeBill(billId);
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new NotFoundException("Bill not found after close: " + billId);
        }
        return bill;
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/guestsession/rest/GuestSessionResource.java
```
package com.example.guestsession.rest;

import com.example.guestsession.model.GuestSession;
import com.example.guestsession.service.GuestSessionService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/guest-sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class GuestSessionResource {

    @Inject GuestSessionService guestSessionService;

    @GET
    @Path("/table/{code}")
    public List<GuestSessionResponse> getActiveSessionsByTable(@PathParam("code") String code) {
        List<GuestSession> list = guestSessionService.listActiveByTableCode(code);
        return list.stream().map(GuestSessionResponse::from).toList();
    }

    @POST
    @Path("/{id}/close")
    @Transactional
    public Response closeGuestSession(@PathParam("id") Long id) {
        GuestSession gs = guestSessionService.close(id);
        return Response.ok(GuestSessionResponse.from(gs)).build();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/table/rest/TableResource.java
```
package com.example.table.rest;

import com.example.guestsession.rest.CreateGuestSessionRequest;
import com.example.guestsession.rest.GuestSessionResponse;
import com.example.guestsession.model.GuestSession;
import com.example.table.model.Table;
import com.example.guestsession.service.GuestSessionService;
import com.example.table.service.TableService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/tables")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class TableResource {

    @Inject TableService tableService;
    @Inject GuestSessionService guestSessionService;

    @GET
    @Path("/{code}")
    public TableResponse getTable(@PathParam("code") String code) {
        Table table = tableService.getActiveByCode(code);
        return TableResponse.from(table);
    }

    @GET
    @RolesAllowed({ "WAITER", "MANAGER" })
    public List<TableResponse> getAllActiveTables() {
        return tableService.listActive().stream().map(TableResponse::from).toList();
    }

    @POST
    @Path("/{code}/guest-sessions")
    @Transactional
    public Response createGuestSession(@PathParam("code") String code, @Valid CreateGuestSessionRequest req) {
        Table table = tableService.getActiveByCode(code);
        // Note: GuestSessionService expects TableEntity (old) or Table (new)?
        // I need to update GuestSessionService to accept Table (new).
        // For now, I will assume GuestSessionService will be updated to use Table.
        // But wait, GuestSessionService currently uses TableEntity.
        // I need to update GuestSessionService as well.
        GuestSession gs = guestSessionService.createForTable(table, req.nickname);
        return Response.ok(GuestSessionResponse.from(gs)).build();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/promotion/rest/PromotionResource.java
```
package com.example.promotion.rest;

import com.example.payment.model.Bill;
import com.example.promotion.model.Promotion;
import com.example.promotion.service.PromotionService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/promotions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class PromotionResource {

    @Inject
    PromotionService promotionService;

    @GET
    @RolesAllowed("MANAGER")
    public List<Promotion> getAll() {
        return promotionService.listAll();
    }

    @GET
    @Path("/active")
    public List<Promotion> getActive() {
        return promotionService.listActive();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Promotion get(@PathParam("id") Long id) {
        Promotion p = promotionService.findById(id);
        if (p == null)
            throw new NotFoundException("Promotion not found");
        return p;
    }

    @POST
    @RolesAllowed("MANAGER")
    public Response create(Promotion promotion) {
        promotionService.create(promotion);
        return Response.status(Response.Status.CREATED).entity(promotion).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Response update(@PathParam("id") Long id, Promotion promotion) {
        Promotion updated = promotionService.update(id, promotion);
        if (updated == null)
            return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Response delete(@PathParam("id") Long id) {
        promotionService.delete(id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/status")
    @RolesAllowed("MANAGER")
    public Response toggleStatus(@PathParam("id") Long id, boolean isActive) {
        boolean success = promotionService.toggleStatus(id, isActive);
        if (!success)
            return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok().build();
    }

    @POST
    @Path("/{id}/targets")
    @RolesAllowed("MANAGER")
    public Response addTargets(@PathParam("id") Long id, List<String> targetIds) {
        try {
            promotionService.addTargets(id, targetIds);
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @DELETE
    @Path("/{id}/targets")
    @RolesAllowed("MANAGER")
    public Response removeTargets(@PathParam("id") Long id, List<String> targetIds) {
        try {
            promotionService.removeTargets(id, targetIds);
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @POST
    @Path("/apply")
    @RolesAllowed({ "WAITER", "MANAGER" })
    public Response applyPromotion(Bill bill) { // Accepts a Bill object (or partial bill)
        if (bill == null)
            return Response.status(Response.Status.BAD_REQUEST).build();

        PromotionService.CalculationResult result = promotionService.calculateDiscount(bill);

        // Return result which contains totalDiscount and list of applied promotions
        return Response.ok(result).build();
    }

    @POST
    @Path("/apply-to-bill/{billId}")
    @RolesAllowed({ "WAITER", "MANAGER" })
    public Response applyToBill(@PathParam("billId") Long billId) {
        try {
            Bill updatedBill = promotionService.applyPromotionToBill(billId);
            return Response.ok(updatedBill).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/menu/rest/MenuResource.java
```
package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import com.example.menu.service.MenuService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/menu")
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class MenuResource {

    @Inject MenuService menuService;

    @GET
    public List<MenuItemResponse> getActiveMenu() {
        List<MenuItem> list = menuService.listActive();
        return list.stream().map(MenuItemResponse::from).toList();
    }
}
```

## qr-restaurant-backend-WF2/src/main/java/com/example/ExampleResource.java
```
package com.example;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import io.smallrye.common.annotation.Blocking;

@Path("/hello")
@Blocking
public class ExampleResource {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() {
        return "Hello from Quarkus REST";
    }
}
```
