package com.Hqm.order.listener;

import com.Hqm.order.config.RabbitMqOrderConfig;
import com.Hqm.order.service.OrderService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderTimeoutListener {

    private final OrderService orderService;

    public OrderTimeoutListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitMqOrderConfig.ORDER_CANCEL_QUEUE)
    public void cancelOrder(Long orderId) {
        orderService.cancelById(orderId, "TIMEOUT");
    }
}
