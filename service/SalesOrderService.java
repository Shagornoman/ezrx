package com.example.ezrx.service;

import com.example.ezrx.dto.OrderRequestDto;
import com.example.ezrx.dto.OrderResponseDto;
import com.example.ezrx.dto.OrderStatsDto;
import com.example.ezrx.dto.OrderListPaginationResponseDto;
import com.example.ezrx.dto.OrderItemRequestDto;
import com.example.ezrx.dto.OrderMapper;
import com.example.ezrx.messaging.SalesProducer;
import com.example.ezrx.model.primary.Customer;
import com.example.ezrx.model.primary.Order;
import com.example.ezrx.model.primary.OrderItem;
import com.example.ezrx.repositories.primary.CustomerRepository;
import com.example.ezrx.repositories.primary.OrderItemRepository;
import com.example.ezrx.repositories.primary.OrderRepository;
import com.example.ezrx.util.OrderIdGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class SalesOrderService {

    private static final Logger logger = LoggerFactory.getLogger(SalesOrderService.class);

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderItemService orderItemService;
    private final OrderMapper orderMapper;
    private final OrderIdGenerator orderIdGenerator; 
    private final OrderItemRepository orderItemRepository;
    private final SalesProducer salesProducer;

    public OrderResponseDto handleSalesOrder(OrderRequestDto request) {
        Order salesOrder;

        switch (request.getAction().toUpperCase()) {
            case "CREATE":
                salesOrder = createSalesOrder(request);
                break;
            case "UPDATE":
                salesOrder = updateSalesOrder(request);
                break;
            case "UPDATE_DETAILS":
                salesOrder = updateSalesOrderDetails(request);
                break;
            case "HEADER_UPDATE":
                salesOrder = headerUpdateSalesOrder(request);
                break;
            case "FULL_ORDER_DELETE":
                deleteSalesOrder(request);
                return OrderResponseDto.builder()
                        .orderId(request.getOrderId())
                        .orderType("SALES")
                        .orderStatus("DELETED")
                        .build();
            default:
                throw new IllegalArgumentException("Invalid action for SalesOrder: " + request.getAction());
        }

        return orderMapper.mapOrderToResponseDto(salesOrder);
    }

    private Order createSalesOrder(OrderRequestDto request) {
        logger.info("Creating sales order - orderNumber: {}, customerId: {}", request.getOrderNumber(), request.getCustomerId());
        
        Customer customer = findCustomerIfProvided(request.getCustomerId());
        String orderId = orderIdGenerator.generateOrderId();
        Order salesOrder = Order.builder()
            .orderId(orderId)                     
            .orderNumber(request.getOrderNumber())
            .addedByUser(request.getAddedByUser())  
            .draftOrderId(request.getDraftOrderId()) 
            .tempDraftId(request.getTempDraftId())  
            .tempOrderId(request.getTempOrderId())   
            .customer(customer)    
            .customerOrgName(customer.getBusinessName())                
            .orderDate(request.getOrderDate() != null
                    ? request.getOrderDate()
                    : LocalDateTime.now())
            .orderType("SALES")
            .paymentStatus(request.getPaymentStatus())
            .orderStatus(request.getOrderStatus() != null
                    ? request.getOrderStatus()
                    : "CREATED")
            .isSmsOrder(request.isSmsOrder())
            .isDraft(false)
            .deliveryAddress(request.getDeliveryAddress())
            .deliveryDate(request.getDeliveryDate())
            .invoiceNumber(request.getInvoiceNumber())
            .invoiceDate(request.getInvoiceDate())
            .remarks(request.getRemarks())
            .discountAmount(request.getDiscountAmount() != null
                    ? request.getDiscountAmount()
                    : 0.0)
            .build();

        Order order = orderRepository.save(salesOrder);
        logger.info("Order header saved - orderId: {}, orderNumber: {}", order.getOrderId(), order.getOrderNumber());
        
        salesOrder.setItems(
                orderItemService.processSalesOrderItems(
                        salesOrder,
                        request.getItems()
                )
        );
        logger.info("Order items processed - orderId: {}, itemCount: {}", order.getOrderId(), 
                salesOrder.getItems() != null ? salesOrder.getItems().size() : 0);
        
        recalculateOrderTotals(order);
        logger.info("Order totals calculated - orderId: {}, totalAmount: {}", order.getOrderId(), order.getTotalAmount());

        // Publish order creation event to sales queue
        salesProducer.publishOrder(request.getOrderId());
        
        return salesOrder;
    }

    private Order updateSalesOrder(OrderRequestDto request) {
        logger.info("Updating sales order (FULL UPDATE) - orderId: {}", request.getOrderId());
        
        Order salesOrder = findOrderById(request.getOrderId());
        if (salesOrder == null) {
            throw new EntityNotFoundException("Order not found with ID: " + request.getOrderId());
        }
        
        logger.info("Order header update starting - orderId: {}", request.getOrderId());
        updateOrderHeader(salesOrder, request);
        logger.info("Order header updated - orderId: {}", request.getOrderId());
        
        logger.info("Processing order items - orderId: {}", request.getOrderId());
        salesOrder.setItems(orderItemService.processSalesOrderItems(salesOrder, request.getItems()));
        logger.info("Order items processed - orderId: {}, itemCount: {}", request.getOrderId(), 
                salesOrder.getItems() != null ? salesOrder.getItems().size() : 0);
        
        recalculateOrderTotals(salesOrder);
        logger.info("Order totals calculated - orderId: {}, totalAmount: {}", request.getOrderId(), salesOrder.getTotalAmount());

        // Publish order update event to sales queue
        salesProducer.publishOrder(request.getOrderId());

        return salesOrder;
    }

 private Order updateSalesOrderDetails(OrderRequestDto request) {
        logger.info("Updating sales order details (ITEMS ONLY) - orderId: {}", request.getOrderId());
        
        Order salesOrder = findOrderById(request.getOrderId());
        if (salesOrder == null) {
            throw new EntityNotFoundException("Order not found with ID: " + request.getOrderId());
        } 
        
        logger.info("Processing order items - orderId: {}", request.getOrderId());
        salesOrder.setItems(orderItemService.processSalesOrderItems(salesOrder, request.getItems()));
        logger.info("Order items processed - orderId: {}, itemCount: {}", request.getOrderId(), 
                salesOrder.getItems() != null ? salesOrder.getItems().size() : 0);
        
        recalculateOrderTotals(salesOrder);
        logger.info("Order totals calculated - orderId: {}, totalAmount: {}", request.getOrderId(), salesOrder.getTotalAmount());

        // Publish order details update event to sales queue
        salesProducer.publishOrder(request.getOrderId());

        return salesOrder;
    }

    private Order headerUpdateSalesOrder(OrderRequestDto request) {
        logger.info("Updating sales order header (HEADER ONLY) - orderId: {}", request.getOrderId());
        
        Order salesOrder = findOrderById(request.getOrderId());
        updateOrderHeader(salesOrder, request);
        logger.info("Order header updated - orderId: {}", request.getOrderId());

        // Publish order header update event to sales queue
        salesProducer.publishOrder(request.getOrderId());

        return salesOrder;
    }
    private void deleteSalesOrder(OrderRequestDto request) {
        Order salesOrder = findOrderById(request.getOrderId());
        if (salesOrder.getItems() != null && !salesOrder.getItems().isEmpty()) {
         
            salesOrder.getItems().forEach(item -> orderItemRepository.delete(item));
        }
        orderRepository.delete(salesOrder);
        salesProducer.publishOrder(request.getOrderId());
    }
    
    public OrderResponseDto getOrderById(String orderId) {
        Order order = findOrderById(orderId);
        return orderMapper.mapOrderToResponseDto(order);
    }


    public List<OrderResponseDto> listAllOrders(String customerId, String addedByUser, LocalDateTime fromDate, LocalDateTime toDate, String orderStatus, String paymentStatus) {
        // delegate filtering to custom repository, which returns pagination DTOs
        List<OrderListPaginationResponseDto> pageDtos = orderRepository.findOrdersByFilters(
                addedByUser,
                null,               // orderId
                customerId,
                null,               // customerName
                fromDate,
                toDate,
                orderStatus,
                paymentStatus,
                null,               // lastOrderId
                null,               // lastDate
                Integer.MAX_VALUE   // no limit
        );

        return pageDtos.stream()
                .map(orderMapper::mapPaginationDtoToResponseDto)
                .collect(Collectors.toList());
    }
    public OrderStatsDto getOrderStats() {
        List<Order> allOrders = orderRepository.findAll();
        long totalOrders = allOrders.size();
        long pendingOrders = allOrders.stream()
                .filter(o -> "PENDING".equalsIgnoreCase(o.getPaymentStatus()))
                .count();
        long paidOrders = allOrders.stream()
                .filter(o -> "PAID".equalsIgnoreCase(o.getPaymentStatus()))
                .count();

        double totalRevenue = allOrders.stream()
                .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount() : 0.0)
                .sum();

        double pendingAmount = allOrders.stream()
                .filter(o -> "PENDING".equalsIgnoreCase(o.getPaymentStatus()))
                .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount() : 0.0)
                .sum();

        return OrderStatsDto.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .paidOrders(paidOrders)
                .totalRevenue(totalRevenue)
                .pendingAmount(pendingAmount)
                .build();
    }

    private void updateOrderHeader(Order order, OrderRequestDto request) {

        updateIfHasText(request.getOrderNumber(), order::setOrderNumber);

        if (request.getCustomerId() != null) {
            order.setCustomer(findCustomerIfProvided(request.getCustomerId()));
        }

        updateIfNotNull(request.getOrderDate(), order::setOrderDate);
        updateIfNotNull(request.getDraftOrderId(), order::setDraftOrderId);
        updateIfHasText(request.getTempDraftId(), order::setTempDraftId);
        updateIfHasText(request.getTempOrderId(), order::setTempOrderId);
        updateIfNotNull(request.getPaymentStatus(), order::setPaymentStatus);
        updateIfNotNull(request.getOrderStatus(), order::setOrderStatus);
        updateIfHasText(request.getDeliveryAddress(), order::setDeliveryAddress);
        updateIfNotNull(request.getDeliveryDate(), order::setDeliveryDate);
        updateIfHasText(request.getInvoiceNumber(), order::setInvoiceNumber);
        updateIfNotNull(request.getInvoiceDate(), order::setInvoiceDate);
        updateIfHasText(request.getRemarks(), order::setRemarks);
        updateIfNotNull(request.getDiscountAmount(), order::setDiscountAmount);

        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    private Order findOrderById(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new EntityNotFoundException("SalesOrder not found with ID: " + orderId));
    }
   
    private Customer findCustomerIfProvided(String customerId) {
        if (customerId == null || customerId.isEmpty()) return null;
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found with ID: " + customerId));
    }

    public OrderResponseDto addItem(String orderId, OrderItemRequestDto request) {
        logger.info("Adding item to order - orderId: {}, productId: {}", orderId, request.getProductId());
        
        Order order = findOrderById(orderId);
        request.setOrderId(orderId);
        orderItemService.addOrderItem(order, order.getItems(), request);
        logger.info("Item added to order - orderId: {}", orderId);
        
        recalculateOrderTotals(order);
        logger.info("Order totals recalculated - orderId: {}, totalAmount: {}", orderId, order.getTotalAmount());
        
        Order savedOrder = orderRepository.save(order);
        
        // Publish order update event to sales queue
        salesProducer.publishOrder(request.getOrderId());
        
        return orderMapper.mapOrderToResponseDto(savedOrder);
    }

    public OrderResponseDto updateItem(String orderId, OrderItemRequestDto request) {
        logger.info("Updating item in order - orderId: {}, orderRow: {}", orderId, request.getOrderRow());
        
        Order order = findOrderById(orderId);
        request.setOrderId(orderId);
        orderItemService.updateOrderItem(order.getItems(), request);
        logger.info("Item updated in order - orderId: {}", orderId);
        
        recalculateOrderTotals(order);
        logger.info("Order totals recalculated - orderId: {}, totalAmount: {}", orderId, order.getTotalAmount());
        
        Order savedOrder = orderRepository.save(order);
        
        // Publish order update event to sales queue
        salesProducer.publishOrder(request.getOrderId());
        
        return orderMapper.mapOrderToResponseDto(savedOrder);
    }

    public OrderResponseDto deleteItem(String orderId, Integer orderRow) {
        logger.info("Deleting item from order - orderId: {}, orderRow: {}", orderId, orderRow);
        
        Order order = findOrderById(orderId);
        OrderItemRequestDto request = OrderItemRequestDto.builder()
                .orderId(orderId)
                .orderRow(orderRow)
                .build();
        orderItemService.deleteOrderItem(order.getItems(), request);
        logger.info("Item deleted from order - orderId: {}", orderId);
        
        recalculateOrderTotals(order);
        logger.info("Order totals recalculated - orderId: {}, totalAmount: {}", orderId, order.getTotalAmount());
        
        Order savedOrder = orderRepository.save(order);
        
        // Publish order update event to sales queue
        salesProducer.publishOrder(request.getOrderId());
        
        return orderMapper.mapOrderToResponseDto(savedOrder);
    }

    private void recalculateOrderTotals(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            order.setSubtotal(0.0);
            order.setVatAmount(0.0);
            order.setDiscountAmount(0.0);
            order.setTotalAmount(0.0);
            return;
        }

        double subtotal = 0.0;
        double vatAmount = 0.0;
        double discountAmount = 0.0;

        for (OrderItem item : order.getItems()) {
            double quantity = item.getQuantity() != null ? item.getQuantity() : 0.0;
            double unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : 0.0;
            subtotal += (quantity * unitPrice);
            vatAmount += (item.getVatAmount() != null ? item.getVatAmount() : 0.0);
            discountAmount += (item.getDiscountAmount() != null ? item.getDiscountAmount() : 0.0);
        }

        order.setSubtotal(subtotal);
        order.setVatAmount(vatAmount);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(subtotal - discountAmount + vatAmount);
    }

    public List<OrderResponseDto> searchOrders(String orderNumber, String customerName) {
        if (orderNumber != null && !orderNumber.isEmpty()) {
            return orderRepository.findByOrderNumberContainingIgnoreCase(orderNumber).stream()
                    .map(orderMapper::mapOrderToResponseDto)
                    .collect(Collectors.toList());
        }
        if (customerName != null && !customerName.isEmpty()) {
            return orderRepository.findByCustomer_CustomerNameContainingIgnoreCase(customerName).stream()
                    .map(orderMapper::mapOrderToResponseDto)
                    .collect(Collectors.toList());
        }
        return new java.util.ArrayList<>();
    }

     public List<OrderListPaginationResponseDto> getOrdersByFilt(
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
        return orderRepository.findOrdersByFilters(
                addedByUser,
                orderId,
                customerId,
                customerName,
                fromDate,
                toDate,
                orderStatus,
                paymentStatus,
                lastOrderId,
                lastDate,
                limit
        );
    }

    private void updateIfHasText(String value, java.util.function.Consumer<String> setter) {
        if (value != null && !value.isBlank()) {
            setter.accept(value);
        }
    }

    private <T> void updateIfNotNull(T value, java.util.function.Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
