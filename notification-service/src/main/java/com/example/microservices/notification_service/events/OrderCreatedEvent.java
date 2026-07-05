package com.example.microservices.notification_service.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
    private String orderNumber;
    private String customerEmailId;
    private BigDecimal totalAmount;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
}
