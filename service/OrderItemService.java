package com.example.ezrx.service;

import com.example.ezrx.dto.OrderItemRequestDto;
import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.model.primary.OrderItemId;
import com.example.ezrx.repositories.primary.OrderItemRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderItemService {
   // private final OrderCalculationService calculationService;
   private final OrderItemRepository orderItemRepository;
    public List<OrderItem> processSalesOrderItems(Order order, List<OrderItemRequestDto> itemRequests) {
        if (itemRequests == null || itemRequests.isEmpty()) {
            return new ArrayList<>();
        }

        List<OrderItem> currentItems = order.getItems();
        if (currentItems == null) {
            currentItems = new ArrayList<>();
        }

        for (OrderItemRequestDto itemRequest : itemRequests) {
            String action = itemRequest.getItemAction();
            
            if (action == null) {
                continue; 
            }

            switch (action.toUpperCase()) {
                case "ADD":
                    addOrderItem(order, currentItems, itemRequest);
                    break;
                case "UPDATE":
                    updateOrderItem(currentItems, itemRequest);
                    break;
                case "DELETE":
                    deleteOrderItem(currentItems, itemRequest);
                    break;
                default:
                
                    break;
            }
        }
        
        return currentItems;
    }
    public void addOrderItem(Order order,
                            List<OrderItem> currentItems,
                            OrderItemRequestDto itemRequest) {
       
        Integer maxOrderRow = orderItemRepository.findMaxOrderRowByOrderId(order.getOrderId());
        if (maxOrderRow == null) {
            maxOrderRow = 0;
        }

        OrderItemId itemId = new OrderItemId(
                order.getOrderId(),
                itemRequest.getProductId(),
                maxOrderRow + 1
        );

        OrderItem newItem = OrderItem.builder()
                .id(itemId)
                .order(order)
                .productName(itemRequest.getProductName())
                .quantity(itemRequest.getQuantity())
                .unitPrice(itemRequest.getUnitPrice())
                .vatPercentage(itemRequest.getVatPercentage() != null ? itemRequest.getVatPercentage() : 0.0)
                .discountPercentage(itemRequest.getDiscountPercentage() != null ? itemRequest.getDiscountPercentage() : 0.0)
                .itemStatus("ACTIVE")
                .build();

        calculateItemTotals(newItem);

         orderItemRepository.save(newItem);
        currentItems.add(newItem);
    }
    public void updateOrderItem(
            List<OrderItem> currentItems,
            OrderItemRequestDto itemRequest) {

        if (itemRequest.getOrderRow() == null) {
            throw new IllegalArgumentException("Order Row is required for UPDATE action");
        }

        OrderItem item = currentItems.stream()
                .filter(i -> i.getId().getOrderRow() == itemRequest.getOrderRow())
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Item with Row " + itemRequest.getOrderRow() + " not found in this order"
                ));




        if (itemRequest.getProductName() != null) {
            item.setProductName(itemRequest.getProductName());
        }

        if (itemRequest.getQuantity() != null) {
            item.setQuantity(itemRequest.getQuantity());
        }

        if (itemRequest.getUnitPrice() != null) {
            item.setUnitPrice(itemRequest.getUnitPrice());
        }

        if (itemRequest.getVatPercentage() != null) {
            item.setVatPercentage(itemRequest.getVatPercentage());
        }

        if (itemRequest.getDiscountPercentage() != null) {
            item.setDiscountPercentage(itemRequest.getDiscountPercentage());
        }
        
        calculateItemTotals(item);
        orderItemRepository.save(item);
    }

    private void calculateItemTotals(OrderItem item) {
        double quantity = item.getQuantity() != null ? item.getQuantity() : 0.0;
        double unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : 0.0;
        double discountPercent = item.getDiscountPercentage() != null ? item.getDiscountPercentage() : 0.0;
        double vatPercent = item.getVatPercentage() != null ? item.getVatPercentage() : 0.0;

        double baseAmount = quantity * unitPrice;
        double discountAmount = baseAmount * (discountPercent / 100.0);
        double amountAfterDiscount = baseAmount - discountAmount;
        double vatAmount = amountAfterDiscount * (vatPercent / 100.0);
        double lineTotal = amountAfterDiscount + vatAmount;

        item.setDiscountAmount(discountAmount);
        item.setVatAmount(vatAmount);
        item.setLineTotal(lineTotal);
    }
    public void deleteOrderItem(
            List<OrderItem> currentItems,
            OrderItemRequestDto itemRequest) {

        OrderItem item = currentItems.stream()
                .filter(i -> i.getId().getOrderRow() == itemRequest.getOrderRow())
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Item with Row " + itemRequest.getOrderRow() + " not found in this order"
                ));

        orderItemRepository.delete(item);
        currentItems.remove(item);
    }
}