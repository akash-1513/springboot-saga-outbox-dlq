package com.example.microservices.order.services;

import com.example.microservices.order.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderSequenceService {

    private final OrderRepository orderRepository;

    public String generateOrderNumber() {
        Long nextValue = orderRepository.getNextOrderSequence();
        return "ORD-" + nextValue;
    }

}
