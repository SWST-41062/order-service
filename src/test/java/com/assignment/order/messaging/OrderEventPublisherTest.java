package com.assignment.order.messaging;

import com.assignment.messaging.OrderCreatedEvent;
import com.assignment.order.exception.DependencyUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void publishesEvent() {
        OrderEventPublisher publisher = new OrderEventPublisher(rabbitTemplate, "order.notifications");
        OrderCreatedEvent event = new OrderCreatedEvent("customer-1", 42L);

        publisher.publish(event);

        verify(rabbitTemplate).convertAndSend("order.notifications", event);
    }

    @Test
    void mapsRabbitFailure() {
        OrderEventPublisher publisher = new OrderEventPublisher(rabbitTemplate, "order.notifications");
        OrderCreatedEvent event = new OrderCreatedEvent("customer-1", 42L);
        doThrow(new AmqpConnectException(new RuntimeException("connection failed")))
                .when(rabbitTemplate).convertAndSend("order.notifications", event);

        assertThatThrownBy(() -> publisher.publish(event))
                .isInstanceOf(DependencyUnavailableException.class)
                .hasMessage("RabbitMQ is unavailable");
    }
}
