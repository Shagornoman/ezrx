package com.example.ezrx.repositories.primary;

import com.example.ezrx.dto.OrderListPaginationResponseDto;
import com.example.ezrx.dto.OrderHisDto;
import com.example.ezrx.dto.OrderItemResponseDto;
import com.example.ezrx.model.primary.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepositoryImpl implements OrderRepositoryCustom {

    // timeout for each query in milliseconds; prevents long-running CPU binding
    private static final int QUERY_TIMEOUT_MS = 5000;

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<OrderListPaginationResponseDto> findOrdersByFilters(
            String addedByUser,
            String orderId,
            String customerId,
            String customerName,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            String orderStatus,
            String paymentStatus,
            String lastOrderId,
            LocalDateTime lastDate,
            int limit
    ) {

        StringBuilder jpql = new StringBuilder(
                "SELECT o FROM Order o WHERE 1=1"
        );
        if (addedByUser != null) {
            jpql.append(" AND o.addedByUser = :addedByUser");
        }

        if (orderId != null) {
            jpql.append(" AND o.orderId LIKE :orderId");
        }
        if (customerId != null) {
            jpql.append(" AND o.customer.customerId = :customerId");
        }
        if (customerName != null) {
            jpql.append(" AND o.customerOrgName LIKE :customerName");
        }
        if (fromDate != null) {
            jpql.append(" AND o.orderDate >= :fromDate");
        }
        if (toDate != null) {
            jpql.append(" AND o.orderDate <= :toDate");
        }
        if (orderStatus != null) {
            jpql.append(" AND o.orderStatus = :orderStatus");
        }
        if (paymentStatus != null) {
            jpql.append(" AND o.paymentStatus = :paymentStatus");
        }
        if (lastOrderId != null && lastDate != null) {
            jpql.append("""
                AND (
                     o.orderDate < :lastDate
                     OR (o.orderDate = :lastDate AND o.orderId < :lastOrderId)
                )
            """);
        }
      

        jpql.append(" ORDER BY o.orderDate DESC, o.orderId DESC");

        TypedQuery<Order> query = em.createQuery(jpql.toString(), Order.class);
        query.setHint("javax.persistence.query.timeout", QUERY_TIMEOUT_MS);

        if (addedByUser != null) {
            query.setParameter("addedByUser", addedByUser);
        }
        if (orderId != null) {
            query.setParameter("orderId", "%" + orderId + "%");
        }
        if (customerId != null) {
            query.setParameter("customerId", customerId);
        }
        if (customerName != null) {
            query.setParameter("customerName", "%" + customerName + "%");
        }
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        if (orderStatus != null) {
            query.setParameter("orderStatus", orderStatus);
        }
        if (paymentStatus != null) {
            query.setParameter("paymentStatus", paymentStatus);
        }
        if (lastOrderId != null && lastDate != null) {
            query.setParameter("lastDate", lastDate);
            query.setParameter("lastOrderId", lastOrderId);
        }
        query.setMaxResults(limit);
        List<Order> orders = query.getResultList();
        // Entity → DTO mapping
        List<OrderListPaginationResponseDto> result = new ArrayList<>();
        for (Order o : orders) {
            result.add(
                OrderListPaginationResponseDto.builder()
                        .addedByUser(o.getAddedByUser())
                        .orderId(o.getOrderId())
                        .customerId(o.getCustomer().getCustomerId())
                        .customerName(o.getCustomerOrgName())
                        .orderType(o.getOrderType())
                        .orderNumber(o.getOrderNumber())
                        .orderDate(o.getOrderDate())
                        .totalAmount(o.getTotalAmount())
                        .orderStatus(o.getOrderStatus())
                        .paymentStatus(o.getPaymentStatus())
                        .createdAt(o.getCreatedAt())
                        .updatedAt(o.getUpdatedAt())
                        .tempDraftId(o.getTempOrderId())
                        .deliveryAddress(o.getDeliveryAddress())
                        .deliveryDate(o.getDeliveryDate())
                        .invoiceNumber(o.getInvoiceNumber())
                        .invoiceDate(o.getInvoiceDate())
                        .remarks(o.getRemarks())
                        .discountAmount(o.getDiscountAmount())
                        .vatAmount(o.getVatAmount())
                        .subtotal(o.getSubtotal())
                        .isSmsOrder(o.isSmsOrder())
                        .isDraft(o.isDraft())
                        .smsSendAt(o.getSmsSendAt())
                        .verifiedBy(o.getVerifiedBy())
                        .verifiedAt(o.getVerifiedAt())
                        .processedBy(o.getProcessedBy())
                        .processedAt(o.getProcessedAt())
                        .deliveredAt(o.getDeliveredAt())
                        .deliveredBy(o.getDeliveredBy())
                        .build()
            );
        }

        return result;
    }

    @Override
    public Double calculateTotalAmountMonthlyUser(String addedByUser, LocalDateTime fromDate, LocalDateTime toDate) {
        String jpql = "SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.addedByUser = :addedByUser" +
                      " AND o.createdAt >= :fromDate AND o.createdAt <= :toDate";
        TypedQuery<Double> query = em.createQuery(jpql, Double.class);
        query.setHint("javax.persistence.query.timeout", QUERY_TIMEOUT_MS);
        query.setParameter("addedByUser", addedByUser);
        query.setParameter("fromDate", fromDate);
        query.setParameter("toDate", toDate);
        Double result = query.getSingleResult();
        return result != null ? result : 0.0;
    }

    @Override
    public Optional<OrderHisDto> findOrderHistoryById(String orderId) {
        String jpql = "SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.orderId = :orderId";
        TypedQuery<Order> query = em.createQuery(jpql, Order.class);
        query.setParameter("orderId", orderId);
        query.setHint("javax.persistence.query.timeout", QUERY_TIMEOUT_MS);
        List<Order> list = query.getResultList();
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Order o = list.get(0);
        return Optional.of(mapToHistoryDto(o));
    }

    private OrderHisDto mapToHistoryDto(Order o) {
        if (o == null) return null;
        OrderHisDto.OrderHisDtoBuilder builder = OrderHisDto.builder()
                .orderId(o.getOrderId())
                .addedByUser(o.getAddedByUser())
                .draftOrderId(o.getDraftOrderId())
                .tempOrderId(o.getTempOrderId())
                .orderNumber(o.getOrderNumber())
                .orderType(o.getOrderType())
                .customerId(o.getCustomer() != null ? o.getCustomer().getCustomerId() : null)
                .tempDraftId(o.getTempDraftId())
                .orderDate(o.getOrderDate())
                .paymentStatus(o.getPaymentStatus())
                .subtotal(o.getSubtotal())
                .vatAmount(o.getVatAmount())
                .discountAmount(o.getDiscountAmount())
                .totalAmount(o.getTotalAmount())
                .orderStatus(o.getOrderStatus())
                .isSmsOrder(o.isSmsOrder())
                .isDraft(o.isDraft())
                .smsSendAt(o.getSmsSendAt())
                .verifiedBy(o.getVerifiedBy())
                .verifiedAt(o.getVerifiedAt())
                .processedBy(o.getProcessedBy())
                .processedAt(o.getProcessedAt())
                .deliveryAddress(o.getDeliveryAddress())
                .deliveryDate(o.getDeliveryDate())
                .deliveredAt(o.getDeliveredAt())
                .deliveredBy(o.getDeliveredBy())
                .invoiceNumber(o.getInvoiceNumber())
                .invoiceDate(o.getInvoiceDate())
                .remarks(o.getRemarks())
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt());
        // optional properties
        if (o.getItems() != null) {
            builder.items(o.getItems().stream().map(item ->
                    OrderItemResponseDto.builder()
                            .orderId(item.getId().getOrderId())
                            .productId(item.getId().getProductCode())
                            .productName(item.getProductName())
                            .quantity(item.getQuantity())
                            .unitPrice(item.getUnitPrice())
                            .vatPercentage(item.getVatPercentage())
                            .vatAmount(item.getVatAmount())
                            .discountPercentage(item.getDiscountPercentage())
                            .discountAmount(item.getDiscountAmount())
                            .lineTotal(item.getLineTotal())
                            .itemStatus(item.getItemStatus())
                            .build()
            ).toList());
        }
        return builder.build();
    }



}
