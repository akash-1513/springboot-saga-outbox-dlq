package com.example.microservices.order.controllers;

import com.example.microservices.order.dtos.CreateOrderRequest;
import com.example.microservices.order.dtos.OrderResponse;
import com.example.microservices.order.dtos.UpdateOrderStatusRequest;
import com.example.microservices.order.enums.OrderStatus;
import com.example.microservices.order.services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.createOrder(orderRequest);
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }

//    @GetMapping("/{orderId}")
//    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long orderId) {
//        OrderResponse orderResponse = orderService.getOrderById(orderId);
//        return ResponseEntity.ok(orderResponse);
//    }
//
//    @GetMapping("/order-number/{orderNumber}")
//    public ResponseEntity<OrderResponse> getOrderByOrderNumber(@PathVariable String orderNumber) {
//        OrderResponse orderResponse = orderService.getOrderByOrderNumber(orderNumber);
//        return ResponseEntity.ok(orderResponse);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<OrderResponse>> getAllOrders() {
//        List<OrderResponse> orders = orderService.getAllOrders();
//        return ResponseEntity.ok(orders);
//    }
//
//    @GetMapping("/customer/{customerId}")
//    public ResponseEntity<List<OrderResponse>> getOrdersByCustomerId(@PathVariable Long customerId) {
//        List<OrderResponse> orders = orderService.getOrdersByCustomerId(customerId);
//        return ResponseEntity.ok(orders);
//    }
//
//    @GetMapping("/status/{orderStatus}")
//    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(@PathVariable OrderStatus orderStatus) {
//        List<OrderResponse> orders = orderService.getOrdersByStatus(orderStatus);
//        return ResponseEntity.ok(orders);
//    }
//
//    @PutMapping("/{orderId}/status")
//    public ResponseEntity<OrderResponse> updateOrderStatus(
//            @PathVariable Long orderId,
//            @Valid @RequestBody UpdateOrderStatusRequest request) {
//        OrderResponse orderResponse = orderService.updateOrderStatus(orderId, request);
//        return ResponseEntity.ok(orderResponse);
//    }
//
//    @PutMapping("/{orderId}/cancel")
//    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId) {
//        OrderResponse orderResponse = orderService.cancelOrder(orderId);
//        return ResponseEntity.ok(orderResponse);
//    }
//
//    @DeleteMapping("/{orderId}")
//    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
//        orderService.deleteOrder(orderId);
//        return ResponseEntity.noContent().build();
//    }
}
