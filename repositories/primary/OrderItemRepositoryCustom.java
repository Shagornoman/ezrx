package com.example.ezrx.repositories.primary;

import java.util.Optional;
import com.example.ezrx.model.primary.OrderItem;

public interface OrderItemRepositoryCustom {
    Optional<OrderItem> findByOrderIdAndOrderRow(String orderId, int orderRow);
    Integer findMaxOrderRowByOrderId(String orderId);
    
}
