package com.example.microservices.notification_service.services;

import com.example.microservices.notification_service.events.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendOrderConfirmationEmail(OrderCreatedEvent event) {
        log.info("=".repeat(60));
        log.info("SENDING EMAIL NOTIFICATION");
        log.info("=".repeat(60));
        log.info("To: {}", event.getCustomerEmailId());
        log.info("Subject: Order Confirmation - {}", event.getOrderNumber());
        log.info("-".repeat(60));
        log.info("");
        log.info("Dear Customer,");
        log.info("");
        log.info("Thank you for your order!");
        log.info("");
        log.info("Order Details:");
        log.info("  Order Number: {}", event.getOrderNumber());
        log.info("  Product: {}", event.getProductName());
        log.info("  Quantity: {}", event.getQuantity());
        log.info("  Price per unit: ${}", event.getPrice());
        log.info("  Total Amount: ${}", event.getTotalAmount());
        log.info("");
        log.info("We will process your order shortly and keep you updated.");
        log.info("");
        log.info("Best regards,");
        log.info("Order Processing Team");
        log.info("=".repeat(60));
        
        // Actual email simulation
        System.out.println("\n✉️  Email sent to " + event.getCustomerEmailId() + " for order " + event.getOrderNumber() + "\n");
    }
}
