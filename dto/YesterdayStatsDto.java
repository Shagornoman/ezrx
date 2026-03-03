
package com.example.ezrx.dto;

public class YesterdayStatsDto {
    private Double totalNetAmount;
    private Double totalInvoiceAmount;
    private Double totalReturnAmount; 

    public Double getTotalNetAmount() {
        return totalNetAmount;
    }
    public void setTotalNetAmount(Double totalNetAmount) {
        this.totalNetAmount = totalNetAmount;
    }
    public Double getTotalInvoiceAmount() {
        return totalInvoiceAmount;
    }
    public void setTotalInvoiceAmount(Double totalInvoiceAmount) {
        this.totalInvoiceAmount = totalInvoiceAmount;
    }
    public Double getTotalReturnAmount() {
        return totalReturnAmount;
    }
    public void setTotalReturnAmount(Double totalReturnAmount) {
        this.totalReturnAmount = totalReturnAmount;
    }
}
