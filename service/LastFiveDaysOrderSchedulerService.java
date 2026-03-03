package com.example.ezrx.scheduler;

import com.example.ezrx.cache.OrdersCacheService;
import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.repositories.primary.OrderRepository;
import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPOutputStream;

@Service
public class LastFiveDaysOrderSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(LastFiveDaysOrderSchedulerService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrdersCacheService ordersCacheService;

    private static final String BASE_PATH = "syncjson/orderslist/";
    private static final int DAYS_TO_SYNC = 20;

    private void cleanupOldSyncFiles() {
        try {
            Path base = Paths.get(BASE_PATH);
            if (!Files.exists(base)) {
                logger.info("No sync files directory found: {}", BASE_PATH);
                return;
            }

            logger.info("Starting cleanup of sync files older than 10 days...");
            long tenDaysAgo = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000);
            AtomicInteger deleted = new AtomicInteger(0);

            Files.list(base)
                    .filter(Files::isDirectory)
                    .forEach(dir -> {
                        try {
                            String userId = dir.getFileName().toString();
                            Path filePath = dir.resolve("orders.json.gz");

                            if (Files.exists(filePath)) {
                                long lastMod = Files.getLastModifiedTime(filePath).toMillis();
                                if (lastMod < tenDaysAgo) {
                                    Files.delete(filePath);
                                    ordersCacheService.remove(userId);
                                    deleted.incrementAndGet();
                                    logger.debug("Deleted old file & cache for user: {}", userId);
                                }
                            }
                        } catch (Exception e) {
                            logger.warn("Cleanup error in user dir {}: {}", dir, e.getMessage());
                        }
                    });

            logger.info("Cleanup finished. Deleted {} old files and cleared cache entries.", deleted.get());
        } catch (Exception e) {
            logger.error("Cleanup failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Asynchronously generates (or regenerates) gzipped JSON file + in-memory cache for the user
     * Returns nothing (void) – success/failure is handled via logs and side effects
     */
    @Async("syncInternalExecutor")
    public void generateLastFiveDaysOrdersForUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            logger.warn("Invalid userId provided for generation");
            return;
        }

        logger.info("Generating fresh orders file for user: {}", userId);

        String userDirPath = BASE_PATH + userId + "/";
        String filePathStr = userDirPath + "orders.json.gz";
        File file = new File(filePathStr);

        // 1. Delete existing file and clear cache
        if (file.exists()) {
            logger.info("Deleting existing file for user: {}", userId);
            if (file.delete()) {
                logger.debug("Old file deleted: {}", filePathStr);
            } else {
                logger.warn("Failed to delete old file: {}", filePathStr);
            }
            ordersCacheService.remove(userId);
        }

        // 2. Ensure directory exists
        File userDir = new File(userDirPath);
        if (!userDir.exists() && !userDir.mkdirs()) {
            logger.error("Failed to create directory: {}", userDirPath);
            return;
        }

        // 3. Fetch recent orders
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(DAYS_TO_SYNC - 1);
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = today.atTime(23, 59, 59);

        List<Order> orders = orderRepository.findByAddedByUserAndUpdatedAtBetweenWithItems(
                userId, start, end);

        if (orders == null || orders.isEmpty()) {
            logger.warn("No orders found in last {} days for user: {}", DAYS_TO_SYNC, userId);
            return;
        }

        // 4. Write gzipped JSON
        try (FileOutputStream fos = new FileOutputStream(file);
             GZIPOutputStream gos = new GZIPOutputStream(fos) {{
                 def.setLevel(java.util.zip.Deflater.BEST_COMPRESSION);
             }};
             JsonGenerator gen = new JsonFactory().createGenerator(gos, JsonEncoding.UTF8)) {

            gen.writeStartObject();

            int totalItems = 0;
            for (Order order : orders) {
                String key = order.getUpdatedAt().toString();
                gen.writeFieldName(key);
                gen.writeStartObject();

                gen.writeStringField("orderId", order.getOrderId());
                gen.writeStringField("orderNumber", order.getOrderNumber() != null ? order.getOrderNumber() : "");
                gen.writeStringField("customerOrgName", order.getCustomerOrgName() != null ? order.getCustomerOrgName() : "");
                gen.writeStringField("orderStatus", order.getOrderStatus());
                gen.writeNumberField("totalAmount", order.getTotalAmount() != null ? order.getTotalAmount() : 0.0);
                gen.writeStringField("addedByUser", order.getAddedByUser());
                gen.writeStringField("draftOrderId", order.getDraftOrderId() != null ? order.getDraftOrderId() : "");
                gen.writeStringField("tempOrderId", order.getTempOrderId() != null ? order.getTempOrderId() : "");
                gen.writeStringField("orderType", order.getOrderType());
                gen.writeStringField("customerId", order.getCustomer() != null ? order.getCustomer().getCustomerId() : "");
                gen.writeStringField("tempDraftId", order.getTempDraftId() != null ? order.getTempDraftId() : "");
                gen.writeStringField("paymentStatus", order.getPaymentStatus());
                gen.writeNumberField("subtotal", order.getSubtotal() != null ? order.getSubtotal() : 0.0);
                gen.writeNumberField("vatAmount", order.getVatAmount() != null ? order.getVatAmount() : 0.0);
                gen.writeNumberField("discountAmount", order.getDiscountAmount() != null ? order.getDiscountAmount() : 0.0);

                List<OrderItem> items = order.getItems() != null ? order.getItems() : new ArrayList<>();
                totalItems += items.size();
                gen.writeArrayFieldStart("items");

                for (OrderItem item : items) {
                    gen.writeStartObject();
                    gen.writeStringField("orderId", item.getId().getOrderId());
                    gen.writeStringField("productId", item.getId().getProductCode());
                    gen.writeStringField("productName", item.getProductName());
                    gen.writeNumberField("quantity", item.getQuantity());
                    gen.writeNumberField("unitPrice", item.getUnitPrice());
                    gen.writeNumberField("lineTotal", item.getLineTotal() != null ? item.getLineTotal() : 0.0);
                    gen.writeEndObject();
                }

                gen.writeEndArray();
                gen.writeEndObject();
            }

            gen.writeEndObject();

            logger.info("Generated file → user: {}, orders: {}, items: {}, path: {}",
                    userId, orders.size(), totalItems, file.getAbsolutePath());

            // 5. Cache immediately after successful write
            cacheFileInMemory(userId, file);

        } catch (Exception e) {
            logger.error("Failed to generate file for user {}: {}", userId, e.getMessage(), e);
            // Optional: delete partial file if exists
            if (file.exists()) {
                try {
                    Files.deleteIfExists(file.toPath());
                } catch (Exception ex) {
                    logger.warn("Failed to clean up partial file: {}", filePathStr);
                }
            }
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    @Async("syncInternalExecutor")
    @Transactional(readOnly = true)
    public void saveLastFiveDaysOrdersPerUser() {
        logger.info("===== Daily Full Orders Rebuild Started (2:00 AM) =====");

        cleanupOldSyncFiles();

        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(DAYS_TO_SYNC - 1);
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = today.atTime(23, 59, 59);

        logger.info("Fetching distinct users active between {} and {}", start, end);

        List<String> activeUsers = orderRepository.findDistinctAddedByUsersInDateRange(start, end);

        if (activeUsers == null || activeUsers.isEmpty()) {
            logger.info("No active users found in last {} days. Nothing to rebuild.", DAYS_TO_SYNC);
            return;
        }

        logger.info("Found {} active users to rebuild", activeUsers.size());

        int successCount = 0;
        for (String userId : activeUsers) {
            if (userId == null || userId.trim().isEmpty()) continue;

            // Just trigger generation – success tracked via logs
            generateLastFiveDaysOrdersForUser(userId);
            // Optional: you could add a short delay or use a counter with callback if needed
            successCount++; // optimistic count – real success is in logs
        }

        logger.info("===== Daily Rebuild Completed =====");
        logger.info("Triggered regeneration for {} users", successCount);
        logger.info("Files location: {}", BASE_PATH);
    }

    private void cacheFileInMemory(String userId, File file) {
        if (file == null || !file.exists()) return;
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            ordersCacheService.put(userId, bytes);
            logger.debug("Cached {} bytes for user: {}", bytes.length, userId);
        } catch (Exception e) {
            logger.warn("Failed to cache file for user {}: {}", userId, e.getMessage());
        }
    }

    public File getLastExistingFileForUser(String userId) {
        String path = BASE_PATH + userId + "/orders.json.gz";
        File file = new File(path);
        return file.exists() ? file : null;
    }

    public byte[] getCachedOrdersBytes(String userId) {
        return ordersCacheService.get(userId);
    }

    /**
     * For controllers: return cached bytes if available,
     * otherwise trigger generation (async) and return what we have (possibly stale/null)
     */
    public byte[] getOrTriggerGeneration(String userId) {
        byte[] cached = ordersCacheService.get(userId);
        if (cached != null) {
            logger.debug("Cache hit for user: {}", userId);
            return cached;
        }

        logger.info("Cache miss - triggering background generation for user: {}", userId);
        generateLastFiveDaysOrdersForUser(userId);  // async call

        // Return null or stale data – client may retry later or get "generating" status
        return null;
    }
}