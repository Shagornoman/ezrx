package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDto {
    private String orderId; 
    private String draftOrderId; 
    private String tempOrderId; 
    private String orderNumber;
    private String customerId; 
    private String addedByUser;
    private String tempDraftId; 
    private String action; 
    private String orderType; 
    private LocalDateTime orderDate;
    private String paymentStatus;
    private String orderStatus;
    private boolean isSmsOrder;
    private String deliveryAddress;
    private LocalDate deliveryDate;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private String remarks;
    private Double discountAmount; 
    private List<OrderItemRequestDto> items;
}
