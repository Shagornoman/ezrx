package com.example.ezrx.model.primary;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @EmbeddedId
    private OrderItemId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("orderId") 
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @Column(name = "product_name")
    private String productName;
    @Column(name = "quantity")
    private Integer quantity;
    @Column(name = "unit_price")
    private Double unitPrice;
    @Column(name = "vat_percentage")
    private Double vatPercentage;
    @Column(name = "vat_amount")
    private Double vatAmount;
    @Column(name = "discount_percentage")
    private Double discountPercentage;
    @Column(name = "discount_amount")
    private Double discountAmount;
    @Column(name = "line_total")
    private Double lineTotal;
    @Column(name = "item_status")
    private String itemStatus;
    @Column(name = "item_type")
    private String itemType;
}
