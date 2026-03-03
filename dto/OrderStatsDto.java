package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatsDto {
    private Long totalOrders;
    private Long pendingOrders;
    private Long paidOrders;
    private Double totalRevenue;
    private Double pendingAmount;
    private Long activeOrders;
    private Double totalValue;
    public Long getTotalOrders() {
        return totalOrders;
    }
    public Long getPendingOrders() {
        return pendingOrders;
    }
    public Long getPaidOrders() {
        return paidOrders;
    }
    public Double getTotalRevenue() {
        return totalRevenue;
    }
    public Double getPendingAmount() {
        return pendingAmount;
    }
    public Long getActiveOrders() {
        return activeOrders;
    }
    public Double getTotalValue() {
        return totalValue;
    }
    
}