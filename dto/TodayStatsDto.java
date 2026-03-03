package com.example.ezrx.dto;


public class TodayStatsDto {
    private Double totalOrdersCount;
    private Double totalCashOrdersCount;
    private Double totalCreditOrdersCount;
    private Double totalDraftOrdersCount;

    public Double getTotalOrdersCount() {
        return totalOrdersCount;
    }
    public void setTotalOrdersCount(Double totalOrdersCount) {
        this.totalOrdersCount = totalOrdersCount;
    }
    public Double getTotalCashOrdersCount() {
        return totalCashOrdersCount;
    }
    public void setTotalCashOrdersCount(Double totalCashOrdersCount) {
        this.totalCashOrdersCount = totalCashOrdersCount;
    }
    public Double getTotalCreditOrdersCount() {
        return totalCreditOrdersCount;
    }
    public void setTotalCreditOrdersCount(Double totalCreditOrdersCount) {
        this.totalCreditOrdersCount = totalCreditOrdersCount;
    }
    public Double getTotalDraftOrdersCount() {
        return totalDraftOrdersCount;
    }
    public void setTotalDraftOrdersCount(Double totalDraftOrdersCount) {
        this.totalDraftOrdersCount = totalDraftOrdersCount;
    }
}
