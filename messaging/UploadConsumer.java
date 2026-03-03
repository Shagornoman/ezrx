package com.example.ezrx.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UploadConsumer {
    @RabbitListener(queues = "${app.queue.upload}")
    public void receive(String message) {
        System.out.println("Upload report: " + message);
    }
}
