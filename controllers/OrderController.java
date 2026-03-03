package com.example.ezrx.controllers;

import com.example.ezrx.dto.*;
import com.example.ezrx.service.OrderProcessingService;
import com.example.ezrx.service.SalesOrderService;
import com.example.ezrx.scheduler.LastFiveDaysOrderSchedulerService;
import com.example.ezrx.messaging.ReportProducer;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderProcessingService orderProcessingService;
    private final SalesOrderService salesOrderService;
    private final ReportProducer reportProducer;
    
    @Autowired
    private LastFiveDaysOrderSchedulerService schedulerService;

    @PostMapping("/process")
    public ResponseEntity<List<OrderResponseDto>> processOrders(@RequestBody OrderProcessingRequest request) {
        List<OrderResponseDto> processedOrders = orderProcessingService.processOrders(request.getOrders());
        reportProducer.send("order-queue", processedOrders.toString()); 
        return ResponseEntity.ok(processedOrders);
    }

    @PostMapping("/sales")
    public ResponseEntity<OrderResponseDto> createSalesOrder(@RequestBody OrderRequestDto request) {
        request.setOrderType("SALES");
        request.setAction("CREATE");
        OrderResponseDto response = orderProcessingService.processSingleOrder(request);
        reportProducer.send("order-queue", response.toString()); 
        return ResponseEntity.ok(response);
    }

    @PutMapping("/sales/{orderId}")
    public ResponseEntity<OrderResponseDto> updateSalesOrder(
            @PathVariable String orderId, 
            @RequestBody OrderRequestDto request) {
        request.setOrderId(orderId);
        request.setOrderType("SALES");
        request.setAction("UPDATE");  
        OrderResponseDto response = orderProcessingService.processSingleOrder(request);
        reportProducer.send("order-queue", response.toString()); 
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/sales/{orderId}/header")
    public ResponseEntity<OrderResponseDto> updateSalesOrderHeader(
            @PathVariable String orderId, 
            @RequestBody OrderRequestDto request) {
        request.setOrderId(orderId);
        request.setOrderType("SALES");
        request.setAction("HEADER_UPDATE");
        OrderResponseDto response = orderProcessingService.processSingleOrder(request);
        reportProducer.send("order-queue", response.toString()); 
        return ResponseEntity.ok(response);
    }

    @PutMapping("/sales/{orderId}/header")
    public ResponseEntity<OrderResponseDto> putSalesOrderHeader(
            @PathVariable String orderId, 
            @RequestBody OrderRequestDto request) {
        request.setOrderId(orderId);
        request.setOrderType("SALES");
        request.setAction("HEADER_UPDATE");
        OrderResponseDto response = orderProcessingService.processSingleOrder(request);
        reportProducer.send("order-queue", response.toString()); 
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sales/{orderId}")
    public ResponseEntity<OrderResponseDto> deleteSalesOrder(@PathVariable String orderId) {
        OrderRequestDto request = new OrderRequestDto();
        request.setOrderId(orderId);
        request.setOrderType("SALES");
        request.setAction("FULL_ORDER_DELETE");
        OrderResponseDto response = orderProcessingService.processSingleOrder(request);
        reportProducer.send("order-queue", response.toString());    
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sales/{orderId}/items")
    public ResponseEntity<OrderResponseDto> addItem(
            @PathVariable String orderId,
            @RequestBody OrderItemRequestDto request) {
        OrderResponseDto response = orderProcessingService.addItem(orderId, request);
        reportProducer.send("order-queue", response.toString());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/sales/{orderId}/items/{orderRow}")
    public ResponseEntity<OrderResponseDto> updateItem(
            @PathVariable String orderId,
            @PathVariable Integer orderRow,
            @RequestBody OrderItemRequestDto request) {
        request.setOrderRow(orderRow);
        OrderResponseDto response = orderProcessingService.updateItem(orderId, request);
        reportProducer.send("order-queue", response.toString());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/sales/{orderId}/items/{orderRow}")
    public ResponseEntity<OrderResponseDto> patchItem(
            @PathVariable String orderId,
            @PathVariable Integer orderRow,
            @RequestBody OrderItemRequestDto request) {
        request.setOrderRow(orderRow);
        OrderResponseDto response = orderProcessingService.updateItem(orderId, request);
        reportProducer.send("order-queue", response.toString());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/sales/{orderId}/items/{orderRow}")
    public ResponseEntity<OrderResponseDto> deleteItem(
            @PathVariable String orderId,
            @PathVariable Integer orderRow) {
        OrderResponseDto response = orderProcessingService.deleteItem(orderId, orderRow);
        reportProducer.send("order-queue", response.toString());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sales/{orderId}")
    public ResponseEntity<OrderResponseDto> getSalesOrder(@PathVariable String orderId) {
        OrderResponseDto response = orderProcessingService.getSalesOrder(orderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/sales")
    public ResponseEntity<List<OrderResponseDto>> listSalesOrders(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String addedByUser,
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) String paymentStatus) {
        List<OrderResponseDto> orders = orderProcessingService.listSalesOrders(customerId, addedByUser, fromDate, toDate, orderStatus, paymentStatus);
        return ResponseEntity.ok(orders);
    }


    @GetMapping("/sales/stats")
    public ResponseEntity<OrderStatsDto> getSalesOrderStats() {
        OrderStatsDto stats = orderProcessingService.getSalesOrderStats();
        return ResponseEntity.ok(stats);
    }


  
    
    @GetMapping("/filter")
    public List<OrderListPaginationResponseDto> getOrdersByFilt(
            @RequestParam(required = false) String addedByUser,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String customerName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String lastOrderId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastDate,
            @RequestParam(defaultValue = "50") int limit
    ) {
        List<OrderListPaginationResponseDto> orders = salesOrderService.getOrdersByFilt(
            addedByUser,
            orderId,
            customerId,
            customerName,
            fromDate,
            toDate,
            orderStatus,
            paymentStatus,
            lastOrderId,
            lastDate,
            limit);
        return orders;
    } 

    @PostMapping("/download")
  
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
