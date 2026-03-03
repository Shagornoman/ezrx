package com.example.ezrx.repositories.primary;

import com.example.ezrx.dto.OrderListPaginationResponseDto;
import com.example.ezrx.model.primary.Order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> , 
    OrderRepositoryCustom  {
    Optional<Order> findByOrderId(String orderId);
    
    List<Order> findByCustomer_CustomerId(String customerId);
    List<Order> findByOrderStatus(String orderStatus);
    List<Order> findByPaymentStatus(String paymentStatus);
    List<Order> findByCustomer_CustomerIdAndOrderStatus(String customerId, String orderStatus);
    List<Order> findByCustomer_CustomerIdAndPaymentStatus(String customerId, String paymentStatus);
    List<Order> findByOrderStatusAndPaymentStatus(String orderStatus, String paymentStatus);
    List<Order> findByCustomer_CustomerIdAndOrderStatusAndPaymentStatus(
        String customerId, String orderStatus, String paymentStatus);
    List<Order> findByOrderNumberContainingIgnoreCase(String orderNumber);
    List<Order> findByCustomer_CustomerNameContainingIgnoreCase(String customerName);
    List<Order> findByIsSmsOrderTrue();
    List<Order> findByDeliveryDate(java.time.LocalDate deliveryDate);
    Optional<Order> findByInvoiceNumber(String invoiceNumber);
  

    List<OrderListPaginationResponseDto> findOrdersByFilters(
            @Param("addedByUser") String addedByUser,
            @Param("orderId") String orderId,
            @Param("customerId") String customerId,
            @Param("customerName") String customerName,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("orderStatus") String orderStatus,
            @Param("paymentStatus") String paymentStatus,
            @Param("lastOrderId") String lastOrderId,
            @Param("lastDate") LocalDateTime lastDate,
            @Param("limit") int limit
    );

    List<Order> findByAddedByUserAndUpdatedAtBetween(
            @Param("addedByUser") String addedByUser,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

   @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.addedByUser = :addedByUser AND o.updatedAt BETWEEN :fromDate AND :toDate")
    List<Order> findByAddedByUserAndUpdatedAtBetweenWithItems(
            @Param("addedByUser") String addedByUser,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );
    
    @Query("SELECT DISTINCT o.addedByUser FROM Order o " +
       "WHERE o.addedByUser IS NOT NULL " +
       "AND o.updatedAt BETWEEN :start AND :end")
    List<String> findDistinctAddedByUsersInDateRange(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end);

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.orderId = :orderId")
    Order findByOrderIdWithItems(@Param("orderId") String orderId);
    @Query("SELECT o.addedByUser FROM Order o WHERE o.orderId = ?1")
        String findAddedByUserByOrderId(String orderId);


    
}