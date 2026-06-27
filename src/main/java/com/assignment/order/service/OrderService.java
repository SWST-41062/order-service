package com.assignment.order.service;

import com.assignment.messaging.OrderCreatedEvent;
import com.assignment.order.client.ProductClient;
import com.assignment.order.dto.CreateOrderRequest;
import com.assignment.order.dto.OrderResponse;
import com.assignment.order.dto.ProductResponse;
import com.assignment.order.entity.Order;
import com.assignment.order.exception.InvalidOrderException;
import com.assignment.order.messaging.OrderEventPublisher;
import com.assignment.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(
            ProductClient productClient,
            OrderRepository orderRepository,
            OrderEventPublisher orderEventPublisher
    ) {
        this.productClient = productClient;
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        if (request.customerId() == null || request.customerId().isBlank()) {
            throw new InvalidOrderException("customerId is required");
        }
        if (request.productId() == null || request.productId() <= 0) {
            throw new InvalidOrderException("productId must be positive");
        }
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new InvalidOrderException("quantity must be positive");
        }

        ProductResponse product = productClient.getProduct(request.productId());
        BigDecimal totalPrice = product.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));

        Order order = new Order(
                request.customerId().trim(),
                product.productId(),
                product.name(),
                request.quantity(),
                totalPrice
        );
        Order savedOrder = orderRepository.save(order);

        orderEventPublisher.publish(new OrderCreatedEvent(savedOrder.getCustomerId(), savedOrder.getOrderId()));
        return toResponse(savedOrder);
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getProductId(),
                order.getProductName(),
                order.getQuantity(),
                order.getTotalPrice()
        );
    }
}
