package com.Hqm.order.mq;

import com.Hqm.order.config.RabbitMqOrderConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderTimeoutPublisher {

    private final RabbitTemplate rabbitTemplate;

    public OrderTimeoutPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrderDelay(Long orderId) {
        if (orderId == null) {
            return;
        }
        rabbitTemplate.convertAndSend(
                RabbitMqOrderConfig.ORDER_EXCHANGE,
                RabbitMqOrderConfig.ORDER_DELAY_ROUTING_KEY,
                orderId
        );
    }
}
