package com.example.ezrx.messaging;

import com.example.ezrx.model.primary.Customer;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Producer for customer events.  Writes a single gz file holding all customers
 * and optionally publishes to a queue (if needed later).
 */
@Service
@RequiredArgsConstructor
public class CustomerProducer {
    private static final Logger logger = LoggerFactory.getLogger(CustomerProducer.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.exchange}")
    private String exchange;

    @Value("${app.queue.customer}")
    private String customerQueue;

    private final String filePath = "syncjson/customers.json.gz";

    /**
     * Publish customer change event (CREATE/UPDATE) and append to gz file.
     */
    public void publishCustomerEvent(Customer customer, String action) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("eventType", "CUSTOMER_UPDATED");
            message.put("action", action);
            message.put("customerId", customer.getCustomerId());
            message.put("name", customer.getCustomerName());
            message.put("businessName", customer.getBusinessName());
            message.put("updatedAt", customer.getUpdatedAt());
            message.put("timestamp", System.currentTimeMillis());

            String jsonMessage = objectMapper.writeValueAsString(message);
            logger.info("Publishing customer event - id: {}, action: {}", customer.getCustomerId(), action);
            rabbitTemplate.convertAndSend(exchange, customerQueue, jsonMessage);
            logger.info("✓ Customer event published");

            writeCustomerToFile(customer);
        } catch (Exception e) {
            logger.error("Error publishing customer event: {}", e.getMessage(), e);
        }
    }

    private void writeCustomerToFile(Customer customer) {
        try {
            Map<String,Object> jsonData = new HashMap<>();
            File file = new File(filePath);
            if (file.exists()) {
                try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(file));
                     InputStreamReader isr = new InputStreamReader(gis);
                     BufferedReader br = new BufferedReader(isr)) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line=br.readLine())!=null) sb.append(line);
                    if(sb.length()>0){
                        jsonData = objectMapper.readValue(sb.toString(), Map.class);
                    }
                }
            }
            Map<String,Object> entry = new HashMap<>();
            entry.put("customerId", customer.getCustomerId());
            entry.put("customerName", customer.getCustomerName());
            entry.put("businessName", customer.getBusinessName());
            // contactPerson/mobile/address not present in Customer entity
            entry.put("createdAt", customer.getCreatedAt());
            entry.put("updatedAt", customer.getUpdatedAt());
            jsonData.put(customer.getCustomerId(), entry);

            try (FileOutputStream fos = new FileOutputStream(file);
                 GZIPOutputStream gos = new GZIPOutputStream(fos);
                 OutputStreamWriter osw = new OutputStreamWriter(gos);
                 BufferedWriter bw = new BufferedWriter(osw)) {
                String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonData);
                bw.write(json);
                bw.flush();
            }
            logger.info("Customer written to file: {}", filePath);
        } catch (IOException e) {
            logger.error("Error writing customer to file: {}", e.getMessage(), e);
        }
    }
}