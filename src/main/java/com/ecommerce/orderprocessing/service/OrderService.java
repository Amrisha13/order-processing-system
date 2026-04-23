package com.ecommerce.orderprocessing.service;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderItem;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for handling order operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    
    /**
     * Create a new order
     */
    @Transactional
    public Order createOrder(Order order) {
        log.info("Creating new order for customer: {}", order.getCustomerName());
        
        // Set order reference for all items
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }
        
        // Set initial status
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());
        
        return savedOrder;
    }
    
    /**
     * Retrieve order by ID
     */
    public Optional<Order> getOrderById(Long id) {
        log.info("Fetching order with ID: {}", id);
        return orderRepository.findById(id);
    }
    
    /**
     * Retrieve all orders
     */
    public List<Order> getAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll();
    }
    
    /**
     * Retrieve orders by status
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        log.info("Fetching orders with status: {}", status);
        return orderRepository.findByStatus(status);
    }
    
    /**
     * Update order status
     */
    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus newStatus) {
        log.info("Updating order {} to status: {}", id, newStatus);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + id));
        
        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);
        
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        
        log.info("Order {} status updated to: {}", id, newStatus);
        return updatedOrder;
    }
    
    /**
     * Cancel an order (only if status is PENDING)
     */
    @Transactional
    public Order cancelOrder(Long id) {
        log.info("Attempting to cancel order: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + id));
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot cancel order. Only orders with PENDING status can be cancelled. Current status: " 
                    + order.getStatus());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
        
        log.info("Order {} cancelled successfully", id);
        return cancelledOrder;
    }
    
    /**
     * Auto-update PENDING orders to PROCESSING
     * This method is called by the scheduled job
     */
    @Transactional
    public int autoUpdatePendingOrders() {
        log.info("Auto-updating PENDING orders to PROCESSING");
        
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        
        for (Order order : pendingOrders) {
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
            log.info("Order {} auto-updated from PENDING to PROCESSING", order.getId());
        }
        
        log.info("Auto-updated {} orders from PENDING to PROCESSING", pendingOrders.size());
        return pendingOrders.size();
    }
    
    /**
     * Validate status transition rules
     */
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Define valid transitions
        boolean isValidTransition = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
            case PROCESSING -> newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false; // Terminal states
        };
        
        if (!isValidTransition) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s", currentStatus, newStatus));
        }
    }
}

