package com.example.microservices.order.services;

import com.example.microservices.order.constants.KafkaTopics;
import com.example.microservices.order.dtos.CreateOrderRequest;
import com.example.microservices.order.dtos.OrderResponse;
import com.example.microservices.order.dtos.UpdateOrderStatusRequest;
import com.example.microservices.order.enums.OrderStatus;
import com.example.microservices.order.enums.OutboxStatus;
import com.example.microservices.order.events.OrderCreatedEvent;
import com.example.microservices.order.exceptions.CustomerNotFoundException;
import com.example.microservices.order.exceptions.InvalidOrderException;
import com.example.microservices.order.exceptions.OrderNotFoundException;
import com.example.microservices.order.exceptions.OrderStatusException;
import com.example.microservices.order.models.Customer;
import com.example.microservices.order.models.Order;
import com.example.microservices.order.models.OutboxEvent;
import com.example.microservices.order.repositories.CustomerRepository;
import com.example.microservices.order.repositories.OrderRepository;
import com.example.microservices.order.repositories.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderSequenceService orderSequenceService;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest orderRequest) {
        log.info("Creating order for customer ID: {}", orderRequest.customerId());
        
        // Validate order request
        validateOrderRequest(orderRequest);
        
        // Validate and fetch customer
        Customer customer = customerRepository.findById(orderRequest.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(orderRequest.customerId()));
        
        // Create order
        Order order = new Order();
        order.setProductName(orderRequest.productName());
        order.setPrice(orderRequest.price());
        order.setQuantity(orderRequest.quantity());
        order.setCustomer(customer);
        
        // Calculate total amount
        BigDecimal totalAmount = orderRequest.price()
                .multiply(BigDecimal.valueOf(orderRequest.quantity()));
        order.setTotalAmount(totalAmount);
        
        // Generate order number
        order.setOrderNumber(orderSequenceService.generateOrderNumber());
        
        // Set initial order status
        order.setOrderStatus(OrderStatus.CREATED);
        
        // Set timestamps
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedDate(now);
        order.setUpdatedDate(now);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with order number: {}", savedOrder.getOrderNumber());

        // event payload
        OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();

        orderCreatedEvent.setOrderNumber(savedOrder.getOrderNumber());
        orderCreatedEvent.setCustomerEmailId(savedOrder.getCustomer().getEmail());
        orderCreatedEvent.setTotalAmount(savedOrder.getTotalAmount());
        orderCreatedEvent.setProductName(savedOrder.getProductName());
        orderCreatedEvent.setPrice(savedOrder.getPrice());
        orderCreatedEvent.setQuantity(savedOrder.getQuantity());


        OutboxEvent outboxEvent = OutboxEvent.builder()
                .aggregateType(KafkaTopics.ORDER_CREATED)
                .aggregateId(savedOrder.getOrderNumber())
                .eventType("ORDER_CREATED")
                .payload(toJson(orderCreatedEvent))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .build();

        outboxEventRepository.save(outboxEvent);
//        // Send order_created message to NotificationService via Kafka
//        kafkaTemplate.send(KafkaTopics.ORDER_CREATED, savedOrder.getOrderNumber(), orderCreatedEvent)
//                .whenComplete((result, ex) -> {
//                    if (ex != null) {
//                        log.error("Kafka publish failed", ex);
//                    } else {
//                        log.info("Published to partition {} offset {}",
//                                result.getRecordMetadata().partition(),
//                                result.getRecordMetadata().offset());
//                    }
//                });
//
        // Convert to response DTO
        return mapToOrderResponse(savedOrder, customer);
    }

//    @Transactional(readOnly = true)
//    public OrderResponse getOrderById(Long orderId) {
//        log.info("Fetching order with ID: {}", orderId);
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new OrderNotFoundException(orderId));
//
//        return mapToOrderResponse(order, order.getCustomer());
//    }
//
//    @Transactional(readOnly = true)
//    public OrderResponse getOrderByOrderNumber(String orderNumber) {
//        log.info("Fetching order with order number: {}", orderNumber);
//
//        Order order = orderRepository.findByOrderNumber(orderNumber)
//                .orElseThrow(() -> new OrderNotFoundException("order number", orderNumber));
//
//        return mapToOrderResponse(order, order.getCustomer());
//    }
//
//    @Transactional(readOnly = true)
//    public List<OrderResponse> getAllOrders() {
//        log.info("Fetching all orders");
//
//        List<Order> orders = orderRepository.findAll();
//        return orders.stream()
//                .map(order -> mapToOrderResponse(order, order.getCustomer()))
//                .collect(Collectors.toList());
//    }
//
//    @Transactional(readOnly = true)
//    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
//        log.info("Fetching orders for customer ID: {}", customerId);
//
//        // Verify customer exists
//        if (!customerRepository.existsById(customerId)) {
//            throw new CustomerNotFoundException(customerId);
//        }
//
//        List<Order> orders = orderRepository.findByCustomerId(customerId);
//        return orders.stream()
//                .map(order -> mapToOrderResponse(order, order.getCustomer()))
//                .collect(Collectors.toList());
//    }
//
//    @Transactional(readOnly = true)
//    public List<OrderResponse> getOrdersByStatus(OrderStatus orderStatus) {
//        log.info("Fetching orders with status: {}", orderStatus);
//
//        List<Order> orders = orderRepository.findByOrderStatus(orderStatus);
//        return orders.stream()
//                .map(order -> mapToOrderResponse(order, order.getCustomer()))
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
//        log.info("Updating status for order ID: {} to {}", orderId, request.orderStatus());
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new OrderNotFoundException(orderId));
//
//        // Validate status transition
//        validateStatusTransition(order.getOrderStatus(), request.orderStatus());
//
//        // Update status
//        order.setOrderStatus(request.orderStatus());
//        order.setUpdatedDate(LocalDateTime.now());
//
//        Order updatedOrder = orderRepository.save(order);
//        log.info("Order status updated successfully for order: {}", updatedOrder.getOrderNumber());
//
//        // Send status update notification
//        try {
//            kafkaTemplate.send(KafkaTopics.ORDER_CREATED, "status_" + updatedOrder.getOrderNumber(), updatedOrder);
//            log.info("Order status update notification sent to Kafka");
//        } catch (Exception e) {
//            log.error("Failed to send Kafka notification for status update", e);
//        }
//
//        return mapToOrderResponse(updatedOrder, order.getCustomer());
//    }
//
//    @Transactional
//    public OrderResponse cancelOrder(Long orderId) {
//        log.info("Canceling order with ID: {}", orderId);
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new OrderNotFoundException(orderId));
//
//        // Check if order can be canceled
//        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
//            throw new OrderStatusException("Cannot cancel a delivered order");
//        }
//
//        if (order.getOrderStatus() == OrderStatus.CANCELED) {
//            throw new OrderStatusException("Order is already canceled");
//        }
//
//        // Update to canceled status
//        order.setOrderStatus(OrderStatus.CANCELED);
//        order.setUpdatedDate(LocalDateTime.now());
//
//        Order canceledOrder = orderRepository.save(order);
//        log.info("Order canceled successfully: {}", canceledOrder.getOrderNumber());
//
//        // Send cancellation notification
//        try {
//            kafkaTemplate.send(KafkaTopics.ORDER_CREATED, "cancel_" + canceledOrder.getOrderNumber(), canceledOrder);
//            log.info("Order cancellation notification sent to Kafka");
//        } catch (Exception e) {
//            log.error("Failed to send Kafka notification for order cancellation", e);
//        }
//
//        return mapToOrderResponse(canceledOrder, order.getCustomer());
//    }
//
//    @Transactional
//    public void deleteOrder(Long orderId) {
//        log.info("Deleting order with ID: {}", orderId);
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new OrderNotFoundException(orderId));
//
//        // Only allow deletion of canceled or created orders
//        if (order.getOrderStatus() != OrderStatus.CANCELED && order.getOrderStatus() != OrderStatus.CREATED) {
//            throw new OrderStatusException("Can only delete orders with CREATED or CANCELED status");
//        }
//
//        orderRepository.delete(order);
//        log.info("Order deleted successfully: {}", order.getOrderNumber());
//    }
//
    private void validateOrderRequest(CreateOrderRequest orderRequest) {
        if (orderRequest.customerId() == null) {
            throw new InvalidOrderException("Customer ID is required");
        }
        
        if (orderRequest.productName() == null || orderRequest.productName().trim().isEmpty()) {
            throw new InvalidOrderException("Product name is required");
        }
        
        if (orderRequest.quantity() == null || orderRequest.quantity() <= 0) {
            throw new InvalidOrderException("Quantity must be greater than zero");
        }
        
        if (orderRequest.price() == null || orderRequest.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderException("Price must be greater than zero");
        }
    }
    
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Cannot change status of canceled orders
        if (currentStatus == OrderStatus.CANCELED) {
            throw new OrderStatusException("Cannot update status of a canceled order");
        }
        
        // Cannot change status of delivered orders
        if (currentStatus == OrderStatus.DELIVERED) {
            throw new OrderStatusException("Cannot update status of a delivered order");
        }
        
        // Status transition validation logic
        switch (currentStatus) {
            case CREATED -> {
                if (newStatus != OrderStatus.PAYMENT_PENDING && newStatus != OrderStatus.CANCELED) {
                    throw new OrderStatusException("Order with CREATED status can only transition to PAYMENT_PENDING or CANCELED");
                }
            }
            case PAYMENT_PENDING -> {
                if (newStatus != OrderStatus.PAID && newStatus != OrderStatus.CANCELED) {
                    throw new OrderStatusException("Order with PAYMENT_PENDING status can only transition to PAID or CANCELED");
                }
            }
            case PAID -> {
                if (newStatus != OrderStatus.SHIPPED && newStatus != OrderStatus.CANCELED) {
                    throw new OrderStatusException("Order with PAID status can only transition to SHIPPED or CANCELED");
                }
            }
            case SHIPPED -> {
                if (newStatus != OrderStatus.DELIVERED) {
                    throw new OrderStatusException("Order with SHIPPED status can only transition to DELIVERED");
                }
            }
        }
    }
    
    private OrderResponse mapToOrderResponse(Order order, Customer customer) {
        return new OrderResponse(
            order.getId(),
            order.getOrderNumber(),
            order.getProductName(),
            order.getQuantity(),
            order.getPrice(),
            order.getTotalAmount(),
            order.getOrderStatus(),
            customer.getId(),
            customer.getName(),
            order.getCreatedDate()
        );
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize outbox payload", e);
        }
    }
}
