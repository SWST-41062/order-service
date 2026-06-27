package com.assignment.messaging;

public record OrderCreatedEvent(String customerId, Long orderId) {
}
