package com.example.ezrx.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class LogConsumer {
    @RabbitListener(queues = "${app.queue.log}")
    public void receive(String message) {
        System.out.println("Log report: " + message);
    }
}
