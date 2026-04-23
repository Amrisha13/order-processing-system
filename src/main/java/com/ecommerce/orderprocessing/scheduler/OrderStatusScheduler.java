package com.ecommerce.orderprocessing.scheduler;

import com.ecommerce.orderprocessing.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for automatically updating order statuses
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStatusScheduler {
    
    private final OrderService orderService;
    
    /**
     * Automatically update PENDING orders to PROCESSING every 5 minutes
     * Runs every 5 minutes (300000 milliseconds)
     */
    @Scheduled(fixedRate = 300000) 
    public void updatePendingOrders() {
        log.info("Starting scheduled job to update PENDING orders to PROCESSING");
        
        try {
            int updatedCount = orderService.autoUpdatePendingOrders();
            log.info("Scheduled job completed. Updated {} orders", updatedCount);
        } catch (Exception e) {
            log.error("Error occurred during scheduled order status update", e);
        }
    }
}

