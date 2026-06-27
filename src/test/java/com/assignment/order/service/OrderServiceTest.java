package com.assignment.order.service;

import com.assignment.messaging.OrderCreatedEvent;
import com.assignment.order.client.ProductClient;
import com.assignment.order.dto.CreateOrderRequest;
import com.assignment.order.dto.OrderResponse;
import com.assignment.order.dto.ProductResponse;
import com.assignment.order.entity.Order;
import com.assignment.order.exception.DependencyUnavailableException;
import com.assignment.order.exception.InvalidOrderException;
import com.assignment.order.exception.ProductNotFoundException;
import com.assignment.order.messaging.OrderEventPublisher;
import com.assignment.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private ProductClient productClient;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderEventPublisher orderEventPublisher;
    @InjectMocks
    private OrderService orderService;

    @Test
    void createsOrderAndPublishesEvent() {
        when(productClient.getProduct(7L))
                .thenReturn(new ProductResponse(7L, "Keyboard", new BigDecimal("75.50")));
        when(orderRepository.save(any(Order.class)))
                .thenReturn(new Order(42L, "customer-1", 7L, "Keyboard", 2, new BigDecimal("151.00")));

        OrderResponse response = orderService.create(new CreateOrderRequest(" customer-1 ", 7L, 2));

        assertThat(response.orderId()).isEqualTo(42L);
        assertThat(response.totalPrice()).isEqualByComparingTo("151.00");

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(orderEventPublisher).publish(eventCaptor.capture());
        assertThat(eventCaptor.getValue()).isEqualTo(new OrderCreatedEvent("customer-1", 42L));
    }

    @Test
    void rejectsInvalidQuantity() {
        CreateOrderRequest request = new CreateOrderRequest("customer-1", 7L, 0);

        assertThatThrownBy(() -> orderService.create(request))
                .isInstanceOf(InvalidOrderException.class)
                .hasMessage("quantity must be positive");
        verify(productClient, never()).getProduct(any());
    }

    @Test
    void propagatesMissingProduct() {
        when(productClient.getProduct(99L)).thenThrow(new ProductNotFoundException(99L));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest("customer-1", 99L, 1)))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void propagatesProductServiceFailure() {
        when(productClient.getProduct(7L))
                .thenThrow(new DependencyUnavailableException("Product Service is unavailable"));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest("customer-1", 7L, 1)))
                .isInstanceOf(DependencyUnavailableException.class);
    }
}
