package com.assignment.order.messaging;

import com.assignment.messaging.OrderCreatedEvent;
import com.assignment.order.exception.DependencyUnavailableException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String queueName;

    public OrderEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.queue}") String queueName
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.queueName = queueName;
    }

    public void publish(OrderCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(queueName, event);
        } catch (AmqpException exception) {
            throw new DependencyUnavailableException("RabbitMQ is unavailable", exception);
        }
    }
}
