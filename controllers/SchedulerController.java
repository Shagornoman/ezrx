package com.example.ezrx.controllers;

import com.example.ezrx.scheduler.LastFiveDaysOrderSchedulerService;
import com.example.ezrx.service.CustomerService;
import com.example.ezrx.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class SchedulerController {

    private static final Logger logger = LoggerFactory.getLogger(SchedulerController.class);

    @Autowired
    private LastFiveDaysOrderSchedulerService schedulerService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProductService productService;

    // ────────────────────────────────────────────────
    //  Manual trigger endpoints (for admin/testing)
    // ────────────────────────────────────────────────

    @GetMapping("/orders/schedule")
    public ResponseEntity<String> triggerSaveLastFiveDaysOrders() {
        try {
            schedulerService.saveLastFiveDaysOrdersPerUser();
            return ResponseEntity.ok("Order scheduler triggered successfully");
        } catch (Exception e) {
            logger.error("Failed to trigger order scheduler", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error executing order scheduler: " + e.getMessage());
        }
    }

    @GetMapping("/customers/schedule")
    public ResponseEntity<String> triggerGenerateCustomers() {
        try {
            customerService.generateCustomersFile();
            return ResponseEntity.ok("Customer file generation triggered successfully");
        } catch (Exception e) {
            logger.error("Failed to trigger customer file generation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating customer file: " + e.getMessage());
        }
    }

    @GetMapping("/products/schedule")
    public ResponseEntity<String> triggerGenerateProducts() {
        try {
            productService.generateProductsFile();
            return ResponseEntity.ok("Product file generation triggered successfully");
        } catch (Exception e) {
            logger.error("Failed to trigger product file generation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error generating product file: " + e.getMessage());
        }
    }

    // ────────────────────────────────────────────────
    //  Download endpoints
    // ────────────────────────────────────────────────

    @GetMapping("/customers/download")
    public ResponseEntity<ByteArrayResource> downloadCustomers() {
        try {
            byte[] data = customerService.getCachedCustomersFileBytes();

            if (data == null || data.length == 0) {
                logger.warn("No cached customers file available");
                return ResponseEntity.notFound().build();
            }

            ByteArrayResource resource = new ByteArrayResource(data);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customers.json.gz")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(data.length)
                    .body(resource);

        } catch (Exception ex) {
            logger.error("Error serving customers file", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Download gzipped order list for a specific user.
     * - Returns cached data immediately if available
     * - Triggers background generation if cache miss
     * - Returns 202 Accepted when generation is triggered
     */
    @GetMapping("/orders/download/{userId}")
    public ResponseEntity<?> downloadOrders(@PathVariable String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("userId is required");
        }

        try {
            byte[] data = schedulerService.getCachedOrdersBytes(userId);

            if (data != null && data.length > 0) {
                logger.debug("Cache hit for user: {}", userId);
                ByteArrayResource resource = new ByteArrayResource(data);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + userId + "-orders.json.gz")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .contentLength(data.length)
                        .body(resource);
            }

            // Cache miss → trigger async generation
            logger.info("Cache miss for user {}. Triggering background generation.", userId);
            schedulerService.generateLastFiveDaysOrdersForUser(userId);

            return ResponseEntity.accepted()
                    .body("File generation started in background. " +
                          "Please try downloading again in a few moments.");

        } catch (Exception ex) {
            logger.error("Error in orders download for user: {}", userId, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal error while processing request");
        }
    }
}