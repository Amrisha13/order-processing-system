package com.ecommerce.orderprocessing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application class for Order Processing System
 */
@SpringBootApplication
@EnableScheduling
public class OrderProcessingApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderProcessingApplication.class, args);
    }
}

