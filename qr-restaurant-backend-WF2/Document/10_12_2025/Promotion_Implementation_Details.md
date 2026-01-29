# Chi tiết Triển khai Tính năng Khuyến mãi (Promotion Implementation Details)

## Tổng quan
Tài liệu này ghi lại các thay đổi và mã nguồn được triển khai cho tính năng Khuyến mãi (`Promotion`) để hỗ trợ giảm giá linh hoạt (theo phần trăm, số tiền cố định) cho nhiều phạm vi áp dụng (toàn bộ, món ăn, danh mục, bàn).

## Lý do Triển khai
Để đáp ứng yêu cầu kinh doanh về việc chạy các chương trình marketing và giảm giá, hệ thống cần một cơ chế linh hoạt để định nghĩa và áp dụng khuyến mãi.
- **Tính linh hoạt**: Hỗ trợ nhiều loại giảm giá (%, tiền mặt) và phạm vi khác nhau.
- **Dễ bảo trì**: Tách biệt logic tính toán khuyến mãi ra khỏi logic thanh toán chính.
- **Khả năng mở rộng**: Dễ dàng thêm các điều kiện mới (ví dụ: giờ vàng, khách hàng thân thiết) trong tương lai.

## Các tập tin đã thay đổi / tạo mới

### 1. Enums (Định nghĩa kiểu)

#### `DiscountType.java`
Đường dẫn: `src/main/java/com/example/common/domain/DiscountType.java`
Mục đích: Xác định loại giảm giá.

```java
package com.example.common.domain;

public enum DiscountType {
    PERCENTAGE,
    FIXED_AMOUNT
}
```

#### `PromotionScope.java`
Đường dẫn: `src/main/java/com/example/common/domain/PromotionScope.java`
Mục đích: Xác định phạm vi áp dụng của khuyến mãi.

```java
package com.example.common.domain;

public enum PromotionScope {
    GLOBAL,
    ITEM,
    CATEGORY,
    TABLE,
    CUSTOMER
}
```

### 2. Entities (Mô hình dữ liệu)

#### `Promotion.java`
Đường dẫn: `src/main/java/com/example/promotion/model/Promotion.java`
Mục đích: Lưu trữ thông tin chính của chương trình khuyến mãi.

```java
package com.example.promotion.model;

import com.example.common.domain.DiscountType;
import com.example.common.domain.PromotionScope;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "promotions")
public class Promotion extends PanacheEntity {

    @Column(nullable = false)
    public String name;
    
    @Column(length = 500)
    public String description;

    @Column(unique = true)
    public String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public DiscountType discountType;

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal discountValue;

    @Column(nullable = false)
    public OffsetDateTime startDate;

    @Column(nullable = false)
    public OffsetDateTime endDate;

    @Column(nullable = false)
    public boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public PromotionScope scope;

    @Column(precision = 12, scale = 2)
    public BigDecimal minOrderValue;

    @com.fasterxml.jackson.annotation.JsonIgnore // Ignore to fix deserialization
    @ManyToOne(optional = false)
    @JoinColumn(name = "promotion_id")
    public Promotion promotion;

    public boolean isValid() {
        OffsetDateTime now = OffsetDateTime.now();
        return isActive && 
               (now.isEqual(startDate) || now.isAfter(startDate)) && 
               (now.isEqual(endDate) || now.isBefore(endDate));
    }
}
```

#### `PromotionTarget.java`
Đường dẫn: `src/main/java/com/example/promotion/model/PromotionTarget.java`
Mục đích: Xác định các đối tượng cụ thể (Món X, Bàn Y) được áp dụng khuyến mãi.

```java
package com.example.promotion.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "promotion_targets")
public class PromotionTarget extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "promotion_id")
    public Promotion promotion;

    @Column(nullable = false)
    public String targetType;

    @Column(nullable = false)
    public String targetId;
}
```

### 3. Repository & Service (Logic nghiệp vụ)

#### `PromotionRepository.java`
Đường dẫn: `src/main/java/com/example/promotion/repository/PromotionRepository.java`
Mục đích: Truy xuất dữ liệu từ database.

```java
package com.example.promotion.repository;

import com.example.common.domain.PromotionScope;
import com.example.promotion.model.Promotion;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class PromotionRepository implements PanacheRepository<Promotion> {

    public List<Promotion> listActive() {
        return find("isActive = true").list();
    }

    public List<Promotion> listActiveByScope(PromotionScope scope) {
        return find("isActive = true and scope = ?1", scope).list();
    }
}
```

#### `PromotionService.java`
Đường dẫn: `src/main/java/com/example/promotion/service/PromotionService.java`
Mục đích: Chứa logic CRUD và đặc biệt là logic **tính toán giảm giá** (`calculateDiscount`).

```java
// Logic tính toán chính
public CalculationResult calculateDiscount(Bill bill) {
    List<Promotion> activePromotions = promotionRepository.listActive();
    BigDecimal totalDiscount = BigDecimal.ZERO;
    List<Promotion> appliedPromotions = new ArrayList<>();

    for (Promotion promo : activePromotions) {
        if (!promo.isValid()) continue;

        // Check Min Order Value
        if (promo.minOrderValue != null && bill.subtotal.compareTo(promo.minOrderValue) < 0) {
            continue;
        }

        BigDecimal discountFromPromo = BigDecimal.ZERO;

        switch (promo.scope) {
            case GLOBAL:
                discountFromPromo = calculateSingleDiscount(bill.subtotal, promo);
                break;
            
            case ITEM:
                // Logic tìm món ăn khớp target
                // ...
                break;
            
            case CATEGORY:
                // Logic tìm danh mục khớp target
                // ...
                break;

            case TABLE:
                // Logic kiểm tra bàn
                break;
        }

        if (discountFromPromo.compareTo(BigDecimal.ZERO) > 0) {
            totalDiscount = totalDiscount.add(discountFromPromo);
            appliedPromotions.add(promo);
        }
    }
    
    // Đảm bảo giảm giá không vượt quá tổng bill
    if (totalDiscount.compareTo(bill.subtotal) > 0) {
        totalDiscount = bill.subtotal;
    }

    return new CalculationResult(totalDiscount, appliedPromotions);
}

// Logic thêm/xóa target
@Transactional
public void addTargets(Long promotionId, List<String> targetIds) {
    // ... logic thêm targets ...
}

@Transactional
public void removeTargets(Long promotionId, List<String> targetIds) {
    // ... logic xóa targets ...
}
```

### 4. Resource (API Endpoint)

#### `PromotionResource.java`
Đường dẫn: `src/main/java/com/example/promotion/rest/PromotionResource.java`
Mục đích: Cung cấp API để quản lý khuyến mãi và tính toán thử.

- `POST /api/promotions`: Tạo khuyến mãi.
- `POST /api/promotions/apply`: Tính toán giảm giá cho một `Bill` (hoặc giỏ hàng).
- `POST /api/promotions/{id}/targets`: Thêm danh sách đối tượng áp dụng.
- `POST /api/promotions/{id}/targets`: Thêm danh sách đối tượng áp dụng.
- `DELETE /api/promotions/{id}/targets`: Xóa danh sách đối tượng áp dụng.
- `POST /api/promotions/apply-to-bill/{billId}`: Áp dụng và lưu giảm giá vào Bill trong DB.

```java
@POST
@Path("/apply")
public Response applyPromotion(Bill bill) { 
    if (bill == null) return Response.status(Response.Status.BAD_REQUEST).build();
    
    PromotionService.CalculationResult result = promotionService.calculateDiscount(bill);
    
    return Response.ok(result).build();
}

```
### 4. Question & Answer

#### Question 1: Promotion khi được tạo dưới type global có được auto set hoặc thay đổi giá của món không, hay phải được set thông qua apply. Work flow cụ thể trong từng trường hợp sẽ như thế nào?

Dựa trên mã nguồn hiện tại trong 
PromotionService.java
, câu trả lời là: Promotion loại GLOBAL KHÔNG tự động thay đổi giá của món ăn trong menu hay database.

Nó hoạt động trên cơ chế áp dụng giảm giá vào tổng hóa đơn (Bill) khi tính toán.

Dưới đây là Work Flow cụ thể cho từng trường hợp bạn quan tâm:

1. Trường hợp: Promotion Global (Giảm giá toàn bộ)
Ví dụ: "Giảm 10% tổng hóa đơn nhân dịp khai trương".

Tạo Promotion: Manager tạo Promotion với scope = GLOBAL, discountType = PERCENTAGE, discountValue = 10.
Hiển thị trên Menu:
Giá các món ăn trên Menu VẪN GIỮ NGUYÊN giá gốc. (Ví dụ: Trà đào 45k vẫn hiện là 45k).
Người dùng order món bình thường.
Khi Tính tiền (Cart/Bill):
Hệ thống gọi API POST /api/promotions/apply (hoặc tích hợp trong lúc tạo Bill).
Hệ thống lấy subtotal (Tổng tiền các món).
Hệ thống tìm thấy Promotion GLOBAL đang active.
Hệ thống tính discountAmount: subtotal * 10%.
Kết quả: Khách hàng thấy Tổng tiền phải trả = subtotal - discountAmount.
2. Trường hợp: Promotion theo Món (Item Scope)
Ví dụ: "Giảm 5k cho món Trà đào".

Tạo Promotion: Manager tạo Promotion với scope = ITEM, discountType = FIXED_AMOUNT, discountValue = 5000, và thêm targetId là ID của món Trà đào.
Hiển thị trên Menu:
Hiện tại, giá trên Menu VẪN LÀ GIÁ GỐC (45k). (Muốn hiện giá khuyến mãi, Frontend cần gọi API lấy danh sách Promotion và tự tính toán để hiển thị label "Giảm giá").
Khi Tính tiền:
Hệ thống quét qua các món trong Bill.
Nếu thấy món "Trà đào", hệ thống áp dụng giảm 5k cho mỗi ly trà đào trong bill.
Tổng giảm giá được cộng dồn vào totalDiscount của cả Bill.
Tóm lại
Workflow hiện tại là "Apply at Checkout" (Áp dụng khi thanh toán), không phải là "Change Base Price" (Thay đổi giá gốc).

Nếu bạn muốn workflow là "Auto set giá món" (tức là sửa luôn giá trong database hoặc hiển thị giá mới ngay trên menu), chúng ta cần thay đổi logic:

Backend: Cần API trả về Menu kèm thông tin Promotion đi kèm món đó.
Frontend: Hiển thị giá gốc bị gạch đi và hiện giá mới.
Bạn có muốn tôi cập nhật
```
