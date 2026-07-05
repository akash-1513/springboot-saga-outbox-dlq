package com.example.microservices.order.dtos;

import com.example.microservices.order.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
    @NotNull(message = "Order status is required")
    OrderStatus orderStatus
) {
}
