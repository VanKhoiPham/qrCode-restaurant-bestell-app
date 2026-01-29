package com.example.order.rest;

import io.smallrye.common.constraint.NotNull;
import jakarta.validation.constraints.Min;
import java.util.List;

public class CreateOrderRequest {
    @NotNull
    public Long guestSessionId;

    public List<ItemRequest> items;

    public static class ItemRequest {
        @NotNull
        public Long menuItemId;
        @Min(1)
        public int quantity;
        public String note;
    }
}
