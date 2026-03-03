package com.example.ezrx.service;

import com.example.ezrx.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.ezrx.service.SalesOrderService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderProcessingService {

    private final SalesOrderService salesOrderService;
    public List<OrderResponseDto> processOrders(List<OrderRequestDto> orderRequests) {
        List<OrderResponseDto> responses = new ArrayList<>();
        
        for (OrderRequestDto request : orderRequests) {
            responses.add(processSingleOrder(request));
        }
        
        return responses;
    }
    public OrderResponseDto processSingleOrder(OrderRequestDto request) {
        validateRequest(request);
        
       return salesOrderService.handleSalesOrder(request);
       
    }

    public OrderResponseDto getSalesOrder(String orderId) {
        return salesOrderService.getOrderById(orderId);
    }
    public OrderResponseDto addItem(String orderId, OrderItemRequestDto request) {
        return salesOrderService.addItem(orderId, request);
    }
    public OrderResponseDto updateItem(String orderId, OrderItemRequestDto request) {
        return salesOrderService.updateItem(orderId, request);
    }
    public OrderResponseDto deleteItem(String orderId, Integer orderRow) {
        return salesOrderService.deleteItem(orderId, orderRow);
    }
    public List<OrderResponseDto> listSalesOrders(String customerId, String addedByUser, LocalDateTime fromDate, LocalDateTime toDate, String orderStatus, String paymentStatus) {
        return salesOrderService.listAllOrders(customerId, addedByUser, fromDate, toDate, orderStatus, paymentStatus);
    }
    public OrderStatsDto getSalesOrderStats() {
        return salesOrderService.getOrderStats();
    }

    public List<OrderResponseDto> searchOrders(String orderNumber, String customerName, String orderType) {
                if ("SALES".equalsIgnoreCase(orderType) || "REGULAR".equalsIgnoreCase(orderType)) {
            return salesOrderService.searchOrders(orderNumber, customerName);
        } else {
            throw new IllegalArgumentException("Invalid order type for search: " + orderType);
        }
    }
    private void validateRequest(OrderRequestDto request) {
        if (request.getAction() == null || request.getAction().isEmpty()) {
            throw new IllegalArgumentException("Action is required");
        }
    }
}