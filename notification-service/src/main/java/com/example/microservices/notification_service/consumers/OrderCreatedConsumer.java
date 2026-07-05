package com.example.microservices.notification_service.consumers;

import com.example.microservices.notification_service.constants.KafkaTopics;
import com.example.microservices.notification_service.events.OrderCreatedEvent;
import com.example.microservices.notification_service.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED)
    public void consumeOrderCreatedEvent(OrderCreatedEvent event, Acknowledgment acknowledgment) {
        log.info("📨 Received order_created event from Kafka topic");
        log.info("Order Number: {}", event.getOrderNumber());
        log.info("Customer Email: {}", event.getCustomerEmailId());
        
        try {
            // Process the event
            notificationService.processOrderCreatedEvent(event);
            
            // Manually commit the offset (acknowledge the message)
            acknowledgment.acknowledge();
            
            log.info("✅ Successfully processed and acknowledged order_created event for order: {}", 
                     event.getOrderNumber());
            
        } catch (Exception e) {
            log.error("❌ Error processing order_created event for order: {}", 
                     event.getOrderNumber(), e);
            // Don't acknowledge - message will be redelivered for retry
            throw e;
        }
    }
}
