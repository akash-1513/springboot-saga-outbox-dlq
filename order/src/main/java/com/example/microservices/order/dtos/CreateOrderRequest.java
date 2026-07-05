package com.example.microservices.order.dtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotBlank(message = "Product name is required")
    String productName,
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity,
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    BigDecimal price,
    
    @NotNull(message = "Customer ID is required")
    Long customerId
) {
}
