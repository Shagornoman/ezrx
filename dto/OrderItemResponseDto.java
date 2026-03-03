package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponseDto {
    private String orderId;
    private String productId;
    private Integer orderRow;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private Double vatPercentage;
    private Double vatAmount;
    private Double discountPercentage;
    private Double discountAmount;
    private Double lineTotal;
    private String itemStatus;
}
