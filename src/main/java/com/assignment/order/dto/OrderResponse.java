package com.assignment.order.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long orderId,
        String customerId,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice
) {
}
