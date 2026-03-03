package com.example.ezrx.model.primary;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemId {

    @Column(name = "order_id")
    private String orderId;

    @Column(name = "product_code")
    private String productCode;

    @Column(name = "order_row")
    private int orderRow;
}

