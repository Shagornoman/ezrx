package com.example.ezrx.messaging;

import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.repositories.primary.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SalesProducer {

    private static final Logger logger = LoggerFactory.getLogger(SalesProducer.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final OrderRepository orderRepository;  // To load full Order by orderId

    @Value("${app.exchange}")
    private String exchange;

    @Value("${app.queue.sales}")
    private String salesQueue;

    /**
     * Publishes full order details (header + items) to sales queue using only orderId.
     * Loads Order from DB internally.
     *
     * @param orderId The ID of the order to publish
     */
    public void publishOrder(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            logger.warn("Invalid/empty orderId received for publish → skipped");
            return;
        }


        try {
            Map<String, Object> message = new HashMap<>();
            message.put("eventType", "ORDER_EVENT");
            message.put("orderId", orderId);
           

            String jsonMessage = objectMapper.writeValueAsString(message);

            rabbitTemplate.convertAndSend(exchange, salesQueue, jsonMessage);


        } catch (Exception e) {
            logger.error(" Failed to publish event - orderId: {}, error: {}", orderId, e.getMessage(), e);
        }
    }
}