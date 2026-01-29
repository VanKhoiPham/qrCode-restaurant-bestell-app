# Chi tiết Triển khai Luồng Đăng nhập (Login Flow Implementation Details)

## Tổng quan
Tài liệu này ghi lại các thay đổi và mã nguồn được triển khai cho tính năng đăng nhập của nhân viên (Manager và Kitchen).

## Các tập tin đã thay đổi / tạo mới

### 1. `StaffService.java` (Cập nhật)
Đường dẫn: `src/main/java/com/example/staff/service/StaffService.java`
Thay đổi: Cập nhật phương thức `verifyPassword` để trả về `Optional<Staff>` và kiểm tra trạng thái `active`.

```java
// Helper method for future authentication
public java.util.Optional<Staff> verifyPassword(String username, String password) {
    return staffRepository.findByUsername(username)
            .filter(staff -> staff.active) // Only allow active staff
            .filter(staff -> BcryptUtil.matches(password, staff.passwordHash));
}
```

### 2. `LoginRequest.java` (Mới)
Đường dẫn: `src/main/java/com/example/staff/rest/LoginRequest.java`
Mục đích: DTO cho yêu cầu đăng nhập.

```java
package com.example.staff.rest;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank(message = "Username is required")
    public String username;

    @NotBlank(message = "Password is required")
    public String password;
}
```

### 3. `LoginResponse.java` (Mới)
Đường dẫn: `src/main/java/com/example/staff/rest/LoginResponse.java`
Mục đích: DTO cho phản hồi đăng nhập, bao gồm thông tin staff và token.

```java
package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;

public class LoginResponse {
    public Long id;
    public String username;
    public String displayName;
    public StaffRole role;
    public String token; // Optional: UUID or simple session ID

    public static LoginResponse from(Staff staff, String token) {
        LoginResponse response = new LoginResponse();
        response.id = staff.id;
        response.username = staff.username;
        response.displayName = staff.displayName;
        response.role = staff.role;
        response.token = token;
        return response;
    }
}
```

### 4. `AuthResource.java` (Mới)
Đường dẫn: `src/main/java/com/example/staff/rest/AuthResource.java`
Mục đích: REST Resource cung cấp endpoint đăng nhập.

```java
package com.example.staff.rest;

import com.example.staff.model.Staff;
import com.example.staff.service.StaffService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response; // Correct import for standard Response
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    StaffService staffService;

    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        Optional<Staff> staffOptional = staffService.verifyPassword(request.username, request.password);

        if (staffOptional.isPresent()) {
            Staff staff = staffOptional.get();
            // Generate a simple token (uuid) for now
            String token = UUID.randomUUID().toString();
            return Response.ok(LoginResponse.from(staff, token)).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }
}
```
