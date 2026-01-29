package com.example.dto.request;

import io.smallrye.common.constraint.NotNull;
import jakarta.validation.constraints.Min;

public class CreateOrderRequest {
    @NotNull public Long guestSessionId;
    @NotNull public Long menuItemId;
    @Min(1)  public int quantity;
    public String note;
}
