package com.example.ezrx.repositories.primary;

import java.util.Optional;

import com.example.ezrx.model.primary.OrderItem;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class OrderItemRepositoryImpl  implements OrderItemRepositoryCustom {
    @PersistenceContext
    private EntityManager emx;
     @Override
    public Integer findMaxOrderRowByOrderId(String orderId) {
        return emx.createQuery(
                "SELECT MAX(o.id.orderRow) FROM OrderItem o WHERE o.order.orderId = :orderId",
                Integer.class
        )
        .setParameter("orderId", orderId)
        .getSingleResult();
    }
    @Override
    public Optional<OrderItem> findByOrderIdAndOrderRow(String orderId, int orderRow) {
        return emx.createQuery(
                "SELECT o FROM OrderItem o WHERE o.order.orderId = :orderId AND o.id.orderRow = :orderRow",
                OrderItem.class
        )
        .setParameter("orderId", orderId)
        .setParameter("orderRow", orderRow)
        .getResultList()
        .stream()
        .findFirst();
    }
}
