package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemRequestDto {
    private String orderId;
    private String itemAction; 
    private String productId;
    private Integer orderRow;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private Double vatPercentage;
    private Double discountPercentage;
}
