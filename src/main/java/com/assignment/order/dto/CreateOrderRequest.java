package com.assignment.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
        @NotBlank(message = "customerId is required") String customerId,
        @NotNull(message = "productId is required") @Positive(message = "productId must be positive") Long productId,
        @NotNull(message = "quantity is required") @Positive(message = "quantity must be positive") Integer quantity
) {
}
