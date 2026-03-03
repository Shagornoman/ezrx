package com.example.ezrx.repositories.primary;

import com.example.ezrx.dto.OrderListPaginationResponseDto;
import com.example.ezrx.dto.OrderHisDto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepositoryCustom {

    List<OrderListPaginationResponseDto> findOrdersByFilters(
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
    );
    Double calculateTotalAmountMonthlyUser(String addedByUser, LocalDateTime fromDate, LocalDateTime toDate);

    /**
     * Fetch single order with items as history DTO.
     */
    Optional<OrderHisDto> findOrderHistoryById(String orderId);

}