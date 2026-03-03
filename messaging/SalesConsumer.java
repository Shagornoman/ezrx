package com.example.ezrx.messaging;

import com.example.ezrx.cache.OrdersCacheService;
import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.repositories.primary.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Component
@RequiredArgsConstructor
public class SalesConsumer {

    private static final Logger logger = LoggerFactory.getLogger(SalesConsumer.class);

    private final ObjectMapper objectMapper;
    private final OrdersCacheService ordersCacheService;
    private final OrderRepository orderRepository;

    private static final String BASE_PATH = "syncjson/orderslist/";
    private static final int BATCH_SIZE = 5;
    private static final int THREAD_POOL_SIZE = 4;
    private static final int QUEUE_CAPACITY = 200;

    private final Map<String, BlockingQueue<OrderEvent>> userQueues = new ConcurrentHashMap<>();
    private final ExecutorService processorPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

    @PostConstruct
    public void init() {
        logger.info("SalesConsumer started | Threads: {}, Batch size: {}", THREAD_POOL_SIZE, BATCH_SIZE);
    }

    @PreDestroy
    public void shutdown() {
        processorPool.shutdown();
        try {
            if (!processorPool.awaitTermination(30, TimeUnit.SECONDS)) {
                processorPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("SalesConsumer shutdown complete");
    }

    @RabbitListener(queues = "${app.queue.sales}")
    public void receiveOrderUpdate(String message) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(message, Map.class);

            String orderId = (String) eventMap.get("orderId");
            if (orderId == null || orderId.trim().isEmpty()) {
                logger.warn("Event missing orderId → dropped: {}", message);
                return;
            }

            String userId = orderRepository.findAddedByUserByOrderId(orderId);
            if (userId == null || userId.trim().isEmpty()) {
                logger.warn("No userId found for orderId: {} → dropped", orderId);
                return;
            }

            OrderEvent event = new OrderEvent(orderId, (String) eventMap.get("action"), eventMap);

            BlockingQueue<OrderEvent> queue = userQueues.computeIfAbsent(userId, uid -> {
                BlockingQueue<OrderEvent> q = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
                processorPool.submit(() -> processUserQueue(uid, q));
                logger.info("Started processor for new user: {}", uid);
                return q;
            });

            if (!queue.offer(event)) {
                logger.warn("Queue full for user {}, dropped order: {}", userId, orderId);
            } else {
                logger.debug("Queued → user: {}, orderId: {}", userId, orderId);
            }

        } catch (Exception e) {
            logger.error("Failed to queue message: {}", message, e);
        }
    }

    private void processUserQueue(String userId, BlockingQueue<OrderEvent> queue) {
        logger.info("Processor started → user: {}", userId);

        while (!Thread.currentThread().isInterrupted()) {
            try {
                List<OrderEvent> batch = new ArrayList<>(BATCH_SIZE);

                for (int i = 0; i < BATCH_SIZE; i++) {
                    OrderEvent event = queue.poll(5, TimeUnit.SECONDS);
                    if (event != null) {
                        batch.add(event);
                    } else if (batch.isEmpty()) {
                        continue;
                    } else {
                        break;
                    }
                }

                if (!batch.isEmpty()) {
                    logger.debug("Batch processing → user: {}, size: {}", userId, batch.size());
                    processBatch(userId, batch);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.info("Processor interrupted → user: {}", userId);
                break;
            } catch (Exception e) {
                logger.error("Batch error → user: {} → {}", userId, e.getMessage(), e);
            }
        }

        logger.info("Processor stopped → user: {}", userId);
    }

 
    private void processBatch(String userId, List<OrderEvent> batch) {
        String userFolderPath = BASE_PATH + userId + "/";
        Path userFolder = Paths.get(userFolderPath);
        try {
            Files.createDirectories(userFolder);
        } catch (IOException e) {
            logger.error("Folder create failed → user: {}", userId, e);
            return;
        }

        File gzFile = new File(userFolderPath + "orders.json.gz");

        Map<String, Object> jsonData = readGzFile(gzFile);

        int processed = 0;
        int skipped = 0;

        for (OrderEvent event : batch) {
            String orderId = event.orderId;
            String action = event.action;

            Order order = orderRepository.findByOrderIdWithItems(orderId);
            Map<String, Object> entry;

            if (order == null) {
               
                logger.warn("Order deleted/not found → writing placeholder | orderId: {}, user: {}", orderId, userId);
                entry = createDeletedPlaceholder(orderId, action);
                skipped++;
            } else {
                entry = buildFullOrderEntry(order);
                processed++;
            }

            String timestamp = LocalDateTime.now().toString();
            jsonData.put(timestamp, entry);
        }

       
        boolean success = writeGzFile(gzFile, jsonData);

        if (success) {
            updateCacheWithGz(userId, gzFile);
            logger.info("Batch processed → gz & cache updated | user: {}, processed: {}, skipped/deleted: {}, total: {}", 
                    userId, processed, skipped, batch.size());
        } else {
            logger.warn("Batch write failed → cache not updated | user: {}", userId);
        }
    }

  
    private Map<String, Object> createDeletedPlaceholder(String orderId, String action) {
        Map<String, Object> entry = new HashMap<>();
        entry.put("orderId", orderId);
        entry.put("action", action != null ? action : "DELETED");
        entry.put("status", "DELETED_OR_NOT_FOUND");
        entry.put("timestamp", LocalDateTime.now().toString());
        entry.put("message", "Order was deleted or not found in database");
        entry.put("items", new ArrayList<>());
        return entry;
    }

    private Map<String, Object> readGzFile(File gzFile) {
        if (!gzFile.exists()) return new HashMap<>();
        try (GZIPInputStream gis = new GZIPInputStream(new FileInputStream(gzFile));
             BufferedReader br = new BufferedReader(new InputStreamReader(gis))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);

            if (sb.length() > 0) {
                return objectMapper.readValue(sb.toString(), Map.class);
            }
        } catch (Exception e) {
            logger.warn("Gz read failed → starting fresh {}: {}", e.getMessage());
        }
        return new HashMap<>();
    }

    private boolean writeGzFile(File gzFile, Map<String, Object> jsonData) {
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(gos))) {

            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonData);
            bw.write(json);
            bw.flush();
            return true;
        } catch (Exception e) {
            logger.error("Gz write failed: {}", e.getMessage(), e);
            return false;
        }
    }

    private void updateCacheWithGz(String userId, File gzFile) {
        try {
            byte[] bytes = Files.readAllBytes(gzFile.toPath());
            ordersCacheService.put(userId, bytes);
            logger.debug("Cache updated → {} bytes | user: {}", bytes.length, userId);
        } catch (Exception e) {
            logger.warn("Cache update failed → user: {}", userId, e.getMessage());
        }
    }

    private Map<String, Object> buildFullOrderEntry(Order order) {
        Map<String, Object> entry = new HashMap<>();

        entry.put("orderId", getSafe(order.getOrderId()));
        entry.put("addedByUser", getSafe(order.getAddedByUser()));
        entry.put("draftOrderId", getSafe(order.getDraftOrderId()));
        entry.put("tempOrderId", getSafe(order.getTempOrderId()));
        entry.put("orderNumber", getSafe(order.getOrderNumber()));
        entry.put("orderType", getSafe(order.getOrderType()));
        entry.put("customerId", order.getCustomer() != null ? getSafe(order.getCustomer().getCustomerId()) : "");
        entry.put("customerOrgName", getSafe(order.getCustomerOrgName()));
        entry.put("tempDraftId", getSafe(order.getTempDraftId()));
        entry.put("orderDate", order.getOrderDate() != null ? order.getOrderDate().toString() : null);
        entry.put("paymentStatus", getSafe(order.getPaymentStatus()));
        entry.put("subtotal", order.getSubtotal() != null ? order.getSubtotal() : 0.0);
        entry.put("vatAmount", order.getVatAmount() != null ? order.getVatAmount() : 0.0);
        entry.put("discountAmount", order.getDiscountAmount() != null ? order.getDiscountAmount() : 0.0);
        entry.put("totalAmount", order.getTotalAmount() != null ? order.getTotalAmount() : 0.0);
        entry.put("orderStatus", getSafe(order.getOrderStatus()));
        entry.put("smsSendAt", order.getSmsSendAt() != null ? order.getSmsSendAt().toString() : null);
        entry.put("verifiedBy", getSafe(order.getVerifiedBy()));
        entry.put("verifiedAt", order.getVerifiedAt() != null ? order.getVerifiedAt().toString() : null);
        entry.put("processedBy", getSafe(order.getProcessedBy()));
        entry.put("processedAt", order.getProcessedAt() != null ? order.getProcessedAt().toString() : null);
        entry.put("deliveryAddress", getSafe(order.getDeliveryAddress()));
        entry.put("deliveryDate", order.getDeliveryDate() != null ? order.getDeliveryDate().toString() : null);
        entry.put("deliveredAt", order.getDeliveredAt() != null ? order.getDeliveredAt().toString() : null);
        entry.put("deliveredBy", getSafe(order.getDeliveredBy()));
        entry.put("invoiceNumber", getSafe(order.getInvoiceNumber()));
        entry.put("invoiceDate", order.getInvoiceDate() != null ? order.getInvoiceDate().toString() : null);
        entry.put("remarks", getSafe(order.getRemarks()));
        entry.put("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().toString() : null);
        entry.put("updatedAt", order.getUpdatedAt() != null ? order.getUpdatedAt().toString() : null);
        entry.put("smsOrder", order.isSmsOrder());
        entry.put("draft", order.isDraft());

        List<Map<String, Object>> itemsList = new ArrayList<>();
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                Map<String, Object> itemEntry = new HashMap<>();
                itemEntry.put("orderId", item.getId() != null ? getSafe(item.getId().getOrderId()) : "");
                itemEntry.put("productId", item.getId() != null ? getSafe(item.getId().getProductCode()) : "");
                itemEntry.put("productName", getSafe(item.getProductName()));
                itemEntry.put("quantity", item.getQuantity());
                itemEntry.put("unitPrice", item.getUnitPrice());
                itemEntry.put("vatPercentage", item.getVatPercentage() != null ? item.getVatPercentage() : 0.0);
                itemEntry.put("vatAmount", item.getVatAmount() != null ? item.getVatAmount() : 0.0);
                itemEntry.put("discountPercentage", item.getDiscountPercentage() != null ? item.getDiscountPercentage() : 0.0);
                itemEntry.put("discountAmount", item.getDiscountAmount() != null ? item.getDiscountAmount() : 0.0);
                itemEntry.put("lineTotal", item.getLineTotal() != null ? item.getLineTotal() : 0.0);
                itemEntry.put("itemStatus", getSafe(item.getItemStatus()));
                itemsList.add(itemEntry);
            }
        }
        entry.put("items", itemsList);

        return entry;
    }

    private String getSafe(Object obj) {
        return obj != null ? obj.toString() : "";
    }

    private static class OrderEvent {
        final String orderId;
        final String action;
        final Map<String, Object> payload;

        OrderEvent(String orderId, String action, Map<String, Object> payload) {
            this.orderId = orderId;
            this.action = action;
            this.payload = payload;
        }
    }
}