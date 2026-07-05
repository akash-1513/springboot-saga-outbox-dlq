package com.example.microservices.order.repositories;

import com.example.microservices.order.enums.OrderStatus;
import com.example.microservices.order.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query(value = "SELECT nextval('order_seq')", nativeQuery = true)
    Long getNextOrderSequence();

    Optional<Order> findByOrderNumber(String orderNumber);
    
    List<Order> findByCustomerId(Long customerId);
    
    List<Order> findByOrderStatus(OrderStatus orderStatus);
    
    List<Order> findByCustomerIdAndOrderStatus(Long customerId, OrderStatus orderStatus);
    
    boolean existsByOrderNumber(String orderNumber);
}
