package com.example.microservices.order.dtos;

import com.example.microservices.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
    Long id,
    String orderNumber,
    String productName,
    Integer quantity,
    BigDecimal price,
    BigDecimal totalAmount,
    OrderStatus orderStatus,
    Long customerId,
    String customerName,
    LocalDateTime createdDate
) {
}
