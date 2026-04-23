package com.ecommerce.orderprocessing;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderItem;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import com.ecommerce.orderprocessing.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @InjectMocks
    private OrderService orderService;
    
    private Order testOrder;
    private OrderItem testItem;
    
    @BeforeEach
    void setUp() {
        testItem = new OrderItem();
        testItem.setId(1L);
        testItem.setProductName("Test Product");
        testItem.setQuantity(2);
        testItem.setPrice(50.0);
        
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setCustomerName("John Doe");
        testOrder.setCustomerEmail("john@example.com");
        testOrder.setStatus(OrderStatus.PENDING);
        testOrder.setItems(new ArrayList<>(List.of(testItem)));
        testItem.setOrder(testOrder);
    }
    
    @Test
    void testCreateOrder_Success() {
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        Order createdOrder = orderService.createOrder(testOrder);
        
        assertNotNull(createdOrder);
        assertEquals(OrderStatus.PENDING, createdOrder.getStatus());
        assertEquals("John Doe", createdOrder.getCustomerName());
        verify(orderRepository, times(1)).save(any(Order.class));
    }
    
    @Test
    void testGetOrderById_Found() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        
        Optional<Order> foundOrder = orderService.getOrderById(1L);
        
        assertTrue(foundOrder.isPresent());
        assertEquals(1L, foundOrder.get().getId());
        verify(orderRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        
        Optional<Order> foundOrder = orderService.getOrderById(999L);
        
        assertFalse(foundOrder.isPresent());
        verify(orderRepository, times(1)).findById(999L);
    }
    
    @Test
    void testGetAllOrders() {
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findAll()).thenReturn(orders);
        
        List<Order> result = orderService.getAllOrders();
        
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAll();
    }
    
    @Test
    void testGetOrdersByStatus() {
        List<Order> pendingOrders = Arrays.asList(testOrder);
        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(pendingOrders);
        
        List<Order> result = orderService.getOrdersByStatus(OrderStatus.PENDING);
        
        assertEquals(1, result.size());
        assertEquals(OrderStatus.PENDING, result.get(0).getStatus());
        verify(orderRepository, times(1)).findByStatus(OrderStatus.PENDING);
    }
    
    @Test
    void testUpdateOrderStatus_ValidTransition() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        Order updatedOrder = orderService.updateOrderStatus(1L, OrderStatus.PROCESSING);
        
        assertEquals(OrderStatus.PROCESSING, updatedOrder.getStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }
    
    @Test
    void testUpdateOrderStatus_InvalidTransition() {
        testOrder.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        
        assertThrows(IllegalStateException.class, () -> {
            orderService.updateOrderStatus(1L, OrderStatus.PENDING);
        });
        
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testUpdateOrderStatus_OrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus(999L, OrderStatus.PROCESSING);
        });
        
        verify(orderRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testCancelOrder_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        Order cancelledOrder = orderService.cancelOrder(1L);
        
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }
    
    @Test
    void testCancelOrder_NotPending() {
        testOrder.setStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        
        assertThrows(IllegalStateException.class, () -> {
            orderService.cancelOrder(1L);
        });
        
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testCancelOrder_OrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.cancelOrder(999L);
        });
        
        verify(orderRepository, times(1)).findById(999L);
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testAutoUpdatePendingOrders() {
        List<Order> pendingOrders = Arrays.asList(testOrder);
        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(pendingOrders);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        int updatedCount = orderService.autoUpdatePendingOrders();
        
        assertEquals(1, updatedCount);
        verify(orderRepository, times(1)).findByStatus(OrderStatus.PENDING);
        verify(orderRepository, times(1)).save(any(Order.class));
    }
    
    @Test
    void testAutoUpdatePendingOrders_NoPendingOrders() {
        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(new ArrayList<>());
        
        int updatedCount = orderService.autoUpdatePendingOrders();
        
        assertEquals(0, updatedCount);
        verify(orderRepository, times(1)).findByStatus(OrderStatus.PENDING);
        verify(orderRepository, never()).save(any(Order.class));
    }
}