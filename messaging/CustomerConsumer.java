package com.example.ezrx.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CustomerConsumer {
    @RabbitListener(queues = "${app.queue.customer}")
    public void receive(String message) {
        System.out.println("Customer report: " + message);
    }
}
