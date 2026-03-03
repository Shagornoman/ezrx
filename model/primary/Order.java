package com.example.ezrx.model.primary;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

   @Id
    @Column(name = "order_id", nullable = false, unique = true)
    private String orderId;
    @Column(name = "order_number")
    private String orderNumber;
    @Column(name = "customer_org_name")
    private String customerOrgName; 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    @Column(name = "temp_order_id")
    private String tempOrderId; 

    @Column(name = "draft_order_id")
    private String draftOrderId;

    @Column(name = "temp_draft_id")
    private String tempDraftId; 

    @Column(name = "order_date")
    private LocalDateTime orderDate;
    @Column(name = "order_type")
    private String orderType; 
    @Column(name = "payment_status")
    private String paymentStatus;
    @Column(name = "subtotal")
    private Double subtotal;
    @Column(name = "vat_amount")
    private Double vatAmount;
    @Column(name = "discount_amount")
    private Double discountAmount;
    @Column(name = "total_amount")
    private Double totalAmount;
    @Column(name = "order_status")
    private String orderStatus;
    @Column(name = "is_sms_order")
    private boolean isSmsOrder;
    @Column(name = "is_draft")
    private boolean isDraft; 
    @Column(name = "sms_send_at")
    private LocalDateTime smsSendAt;
    @Column(name = "verified_by")
    private String verifiedBy;
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    @Column(name = "processed_by")
    private String processedBy;
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    @Column(name = "delivery_address")
    private String deliveryAddress;
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    @Column(name = "delivered_by")
    private String deliveredBy;
    @Column(name = "district")
    private String district;
    @Column(name = "upazila")
    private String upazila;
    @Column(name = "thana")
    private String thana;
    @Column(name = "invoice_number")
    private String invoiceNumber;
    @Column(name = "invoice_date")
    private LocalDate invoiceDate;
    @Column(name = "remarks")
    private String remarks;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")    
    private LocalDateTime updatedAt;
    @Column(name = "added_by_user")    
    private String addedByUser;

    @OneToMany(
    mappedBy = "order",
    fetch = FetchType.LAZY,
    cascade = {},
    orphanRemoval = false
    )
    private List<OrderItem> items;

  
}
