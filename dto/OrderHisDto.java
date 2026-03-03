package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.example.ezrx.dto.OrderItemResponseDto;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderHisDto {
    private String orderId;
    private String addedByUser;
    private String draftOrderId; 
    private String tempOrderId; 

    private String orderNumber;
    private String orderType; 

    private String customerId; 
    private String tempDraftId;

    private LocalDateTime orderDate;
    private String paymentStatus;
    private Double subtotal;
    private Double vatAmount;
    private Double discountAmount;
    private Double totalAmount;
    private String orderStatus;
    private boolean isSmsOrder;
    private boolean isDraft;
    private LocalDateTime smsSendAt;
    private String verifiedBy;
    private LocalDateTime verifiedAt;
    private String processedBy;
    private LocalDateTime processedAt;
    private String deliveryAddress;
    private LocalDate deliveryDate;
    private LocalDateTime deliveredAt;
    private String deliveredBy;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDate lastSyncDate;
    private List<OrderItemResponseDto> items;
    
}
