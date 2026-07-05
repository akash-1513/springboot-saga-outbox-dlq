package com.example.microservices.notification_service.services;

import com.example.microservices.notification_service.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final EmailService emailService;

    public void processOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Processing order_created event for order: {}", event.getOrderNumber());
        
        try {
            // Send email notification
            emailService.sendOrderConfirmationEmail(event);
            
            log.info("Successfully processed notification for order: {}", event.getOrderNumber());
            
        } catch (Exception e) {
            log.error("Failed to process notification for order: {}", event.getOrderNumber(), e);
            throw e;
        }
    }
}
