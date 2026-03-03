package com.example.ezrx.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderProcessingRequest {
    private List<OrderRequestDto> orders;
}
