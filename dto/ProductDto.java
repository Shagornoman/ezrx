package com.example.ezrx.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductDto {
    private String xitem;
    private String xdesc;
    private BigDecimal xstdcost;
    private BigDecimal xstdprice;
}
