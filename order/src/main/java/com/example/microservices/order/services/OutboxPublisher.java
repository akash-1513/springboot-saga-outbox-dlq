package com.example.microservices.order.services;

import com.example.microservices.order.events.OrderCreatedEvent;
import com.example.microservices.order.models.OutboxEvent;
import com.example.microservices.order.repositories.OutboxEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final int MAX_RETRIES = 5;

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void publishPending() {
        log.info("Publishing new order events to the outbox");
        List<OutboxEvent> batch = outboxRepository.lockNextBatch(100);
        if (batch.isEmpty()) return;

        for (OutboxEvent event : batch) {
            try {
                OrderCreatedEvent payloadObj = objectMapper.readValue(event.getPayload(), OrderCreatedEvent.class);
                SendResult<String, Object> result = kafkaTemplate.send(
                        event.getAggregateType(), // topic-name
                        event.getAggregateId(),   // partition key -> ordering per aggregate
                        payloadObj  // json payload
                ).get(3, TimeUnit.SECONDS);

                event.markPublished();
            } catch (Exception ex) {
                event.incrementRetry();
                if (event.getRetryCount() >= MAX_RETRIES) {
                    event.markFailed(); // alert / manual DLQ replay
                }
            }
        }
        outboxRepository.saveAll(batch);
    }
}
