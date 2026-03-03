package com.example.ezrx.dto;

//import com.example.ezrx.model.primary.DraftOrder;
//import com.example.ezrx.model.primary.DraftOrderItem;
import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import org.springframework.stereotype.Component;

import com.example.ezrx.dto.OrderListPaginationResponseDto;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponseDto mapOrderToResponseDto(Order order) {
        if (order == null) return null;
        return OrderResponseDto.builder()
                .addedByUser(order.getAddedByUser())
                .orderId(order.getOrderId())
                .orderNumber(order.getOrderNumber())
                .orderType(order.getOrderType())
                .draftOrderId(order.getDraftOrderId())
                .tempOrderId(order.getTempOrderId())
                .tempDraftId(order.getTempDraftId())
                .customerId(order.getCustomer() != null ? String.valueOf(order.getCustomer().getCustomerId()) : null)
                .orderDate(order.getOrderDate())
                .paymentStatus(order.getPaymentStatus())
                .subtotal(order.getSubtotal())
                .vatAmount(order.getVatAmount())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus())
                .isSmsOrder(order.isSmsOrder())
                .isDraft(order.isDraft())
                .smsSendAt(order.getSmsSendAt())
                .verifiedBy(order.getVerifiedBy())
                .verifiedAt(order.getVerifiedAt())
                .processedBy(order.getProcessedBy())
                .processedAt(order.getProcessedAt())
                .deliveryAddress(order.getDeliveryAddress())
                .deliveryDate(order.getDeliveryDate())
                .deliveredAt(order.getDeliveredAt())
                .deliveredBy(order.getDeliveredBy())
                .invoiceNumber(order.getInvoiceNumber())
                .invoiceDate(order.getInvoiceDate())
                .remarks(order.getRemarks())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getItems() != null ? order.getItems().stream().map(this::mapOrderItemToResponseDto).collect(Collectors.toList()) : null)
                .build();
    }
/*
    public OrderResponseDto mapDraftOrderToResponseDto(DraftOrder draftOrder) {
        if (draftOrder == null) return null;
        return OrderResponseDto.builder()
                .draftOrderId(draftOrder.getDraftOrderId())
                .orderNumber(draftOrder.getOrderNumber())
                .orderType(draftOrder.getOrderType())
                .customerId(draftOrder.getCustomer() != null ? String.valueOf(draftOrder.getCustomer().getCustomerId()) : null)
                .orderDate(draftOrder.getOrderDate())
                .paymentStatus(draftOrder.getPaymentStatus())
                .subtotal(draftOrder.getSubtotal())
                .vatAmount(draftOrder.getVatAmount())
                .discountAmount(draftOrder.getDiscountAmount())
                .totalAmount(draftOrder.getTotalAmount())
                .orderStatus(draftOrder.getOrderStatus())
                .isSmsOrder(draftOrder.isSmsOrder())
                .isDraft(draftOrder.isDraft())
                .smsSendAt(draftOrder.getSmsSendAt())
                .verifiedBy(draftOrder.getVerifiedBy())
                .verifiedAt(draftOrder.getVerifiedAt())
                .processedBy(draftOrder.getProcessedBy())
                .processedAt(draftOrder.getProcessedAt())
                .deliveryAddress(draftOrder.getDeliveryAddress())
                .deliveryDate(draftOrder.getDeliveryDate())
                .deliveredAt(draftOrder.getDeliveredAt())
                .deliveredBy(draftOrder.getDeliveredBy())
                .invoiceNumber(draftOrder.getInvoiceNumber())
                .invoiceDate(draftOrder.getInvoiceDate())
                .remarks(draftOrder.getRemarks())
                .createdAt(draftOrder.getCreatedAt())
                .updatedAt(draftOrder.getUpdatedAt())
                .items(draftOrder.getItems() != null ? draftOrder.getItems().stream().map(this::mapDraftOrderItemToResponseDto).collect(Collectors.toList()) : null)
                .build();
    } */

    public OrderItemResponseDto mapOrderItemToResponseDto(OrderItem item) {
        if (item == null) return null;
        return OrderItemResponseDto.builder()
                .orderId(item.getId().getOrderId())
                .productId(item.getId().getProductCode())
                .orderRow(item.getId().getOrderRow())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .vatPercentage(item.getVatPercentage())
                .vatAmount(item.getVatAmount())
                .discountPercentage(item.getDiscountPercentage())
                .discountAmount(item.getDiscountAmount())
                .lineTotal(item.getLineTotal())
                .itemStatus(item.getItemStatus())
                .build();
    }

    public OrderResponseDto mapPaginationDtoToResponseDto(OrderListPaginationResponseDto dto) {
        if (dto == null) return null;
        return OrderResponseDto.builder()
                .addedByUser(dto.getAddedByUser())
                .orderId(dto.getOrderId())
                .orderNumber(dto.getOrderNumber())
                .orderType(dto.getOrderType())
                .draftOrderId(dto.getDraftOrderId())
                .tempOrderId(dto.getTempOrderId())
                .tempDraftId(dto.getTempDraftId())
                .customerId(dto.getCustomerId())
                .orderDate(dto.getOrderDate())
                .paymentStatus(dto.getPaymentStatus())
                .subtotal(dto.getSubtotal())
                .vatAmount(dto.getVatAmount())
                .discountAmount(dto.getDiscountAmount())
                .totalAmount(dto.getTotalAmount())
                .orderStatus(dto.getOrderStatus())
                .isSmsOrder(dto.isSmsOrder())
                .isDraft(dto.isDraft())
                .smsSendAt(dto.getSmsSendAt())
                .verifiedBy(dto.getVerifiedBy())
                .verifiedAt(dto.getVerifiedAt())
                .processedBy(dto.getProcessedBy())
                .processedAt(dto.getProcessedAt())
                .deliveryAddress(dto.getDeliveryAddress())
                .deliveryDate(dto.getDeliveryDate())
                .deliveredAt(dto.getDeliveredAt())
                .deliveredBy(dto.getDeliveredBy())
                .invoiceNumber(dto.getInvoiceNumber())
                .invoiceDate(dto.getInvoiceDate())
                .remarks(dto.getRemarks())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                // pagination DTO doesn't include items
                .build();
    }
/*
    public OrderItemResponseDto mapDraftOrderItemToResponseDto(DraftOrderItem item) {
        if (item == null) return null;
        return OrderItemResponseDto.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .vatPercentage(item.getVatPercentage())
                .vatAmount(item.getVatAmount())
                .discountPercentage(item.getDiscountPercentage())
                .discountAmount(item.getDiscountAmount())
                .lineTotal(item.getLineTotal())
                .itemStatus(item.getItemStatus())
                .build();
    }
    */
}
