package com.example.ezrx.repositories.primary;

import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.model.primary.OrderItemId;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, OrderItemId>, OrderItemRepositoryCustom {
    List<OrderItem> findByOrder_OrderId(String orderId);
    List<OrderItem> findById_ProductCode(String productCode);
    List<OrderItem> findByOrder_Customer_CustomerId(String customerId);
    List<OrderItem> findByOrder_Customer_CustomerIdAndId_ProductCode(String customerId, String productCode);
    List<OrderItem> findByOrder_OrderDate(LocalDate date);
    List<OrderItem> findByOrder_OrderDateBetween(LocalDate startDate, LocalDate endDate);

    
   
    void deleteAllByOrder(Order order);
    void deleteByOrder_OrderId(String orderId);
  
}
