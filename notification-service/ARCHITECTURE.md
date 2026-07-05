# Complete Architecture Diagram

## System Overview

```
┌──────────────────────────────────────────────────────────────────────────┐
│                          ORDER SERVICE                                    │
│                         (Port: 8080)                                      │
├──────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  POST /api/order/create                                                  │
│  {                                                                        │
│    "productName": "Laptop",                                              │
│    "quantity": 2,                                                        │
│    "price": 999.99,                                                      │
│    "customerId": 1                                                       │
│  }                                                                        │
│                                                                           │
│  OrderService.createOrder()                                              │
│     ├─▶ Saves Order to PostgreSQL                                       │
│     │                                                                     │
│     └─▶ Creates OrderCreatedEvent                                        │
│         {                                                                 │
│           orderNumber: "ORD-1001",                                       │
│           customerEmailId: "john@example.com",                           │
│           totalAmount: 1999.98,                                          │
│           productName: "Laptop",                                         │
│           price: 999.99,                                                 │
│           quantity: 2                                                    │
│         }                                                                 │
│                                                                           │
│     └─▶ kafkaTemplate.send("order_created", event)                      │
│                                                                           │
└───────────────────────────────┬──────────────────────────────────────────┘
                                │
                                │ Kafka Producer
                                │
                                ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                          APACHE KAFKA                                     │
│                       (localhost:9092)                                    │
├──────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  Topic: order_created                                                    │
│  ├─ Partition 0: [Event 1] [Event 2] ...                               │
│  ├─ Consumer Group: notification-service-group                           │
│  └─ Offset Management: Manual Acknowledgment                            │
│                                                                           │
└───────────────────────────────┬──────────────────────────────────────────┘
                                │
                                │ Kafka Consumer
                                │
                                ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                     NOTIFICATION SERVICE                                  │
│                         (Port: 8081)                                      │
├──────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  @KafkaListener(topics = "order_created")                                │
│  OrderCreatedConsumer.consumeOrderCreatedEvent()                         │
│     │                                                                     │
│     ├─▶ Deserializes JSON to OrderCreatedEvent                          │
│     │                                                                     │
│     ├─▶ NotificationService.processOrderCreatedEvent()                  │
│     │      │                                                              │
│     │      └─▶ EmailService.sendOrderConfirmationEmail()                │
│     │             │                                                       │
│     │             └─▶ Console Output:                                    │
│     │                 ============================================        │
│     │                 SENDING EMAIL NOTIFICATION                         │
│     │                 To: john@example.com                               │
│     │                 Subject: Order Confirmation - ORD-1001             │
│     │                 Order Details...                                   │
│     │                 ============================================        │
│     │                                                                     │
│     │                 ✉️  Email sent to john@example.com!               │
│     │                                                                     │
│     └─▶ acknowledgment.acknowledge()                                    │
│         (Commits Kafka offset - message processed)                       │
│                                                                           │
└──────────────────────────────────────────────────────────────────────────┘
```

## Component Details

### Order Service Components
```
controllers/
  └── OrderController.java
services/
  └── OrderService.java
events/
  └── OrderCreatedEvent.java (Producer)
config/
  └── KafkaConfiguration.java (Producer Config)
```

### Notification Service Components
```
consumers/
  └── OrderCreatedConsumer.java (@KafkaListener)
events/
  └── OrderCreatedEvent.java (Consumer DTO)
services/
  ├── NotificationService.java
  └── EmailService.java
config/
  └── KafkaConsumerConfig.java
constants/
  └── KafkaTopics.java
```

## Message Flow Sequence

```
┌──────────┐         ┌──────────┐         ┌─────────┐         ┌──────────────┐
│  Client  │         │  Order   │         │  Kafka  │         │ Notification │
│          │         │ Service  │         │         │         │   Service    │
└────┬─────┘         └────┬─────┘         └────┬────┘         └──────┬───────┘
     │                    │                    │                      │
     │ POST /api/order    │                    │                      │
     │   /create          │                    │                      │
     ├───────────────────▶│                    │                      │
     │                    │                    │                      │
     │                    │ Save to DB         │                      │
     │                    │──────────┐         │                      │
     │                    │          │         │                      │
     │                    │◀─────────┘         │                      │
     │                    │                    │                      │
     │                    │ Publish Event      │                      │
     │                    │   to topic         │                      │
     │                    ├───────────────────▶│                      │
     │                    │                    │                      │
     │ 201 Created        │                    │ Poll for messages    │
     │◀───────────────────┤                    │◀─────────────────────┤
     │                    │                    │                      │
     │                    │                    │ Consume Event        │
     │                    │                    ├─────────────────────▶│
     │                    │                    │                      │
     │                    │                    │                      │ Process Event
     │                    │                    │                      │──────────┐
     │                    │                    │                      │          │
     │                    │                    │                      │◀─────────┘
     │                    │                    │                      │
     │                    │                    │                      │ Send Email
     │                    │                    │                      │ (Console)
     │                    │                    │                      │──────────┐
     │                    │                    │                      │          │
     │                    │                    │                      │◀─────────┘
     │                    │                    │                      │
     │                    │                    │ Acknowledge          │
     │                    │                    │◀─────────────────────┤
     │                    │                    │                      │
     │                    │                    │ Commit Offset        │
     │                    │                    │──────────┐           │
     │                    │                    │          │           │
     │                    │                    │◀─────────┘           │
     │                    │                    │                      │
```

## Technologies Used

| Component             | Technology                    |
|-----------------------|-------------------------------|
| Order Service         | Spring Boot 3.5.16           |
| Notification Service  | Spring Boot 3.5.16           |
| Message Broker        | Apache Kafka                  |
| Serialization         | JSON (Jackson)                |
| Language              | Java 21                       |
| Build Tool            | Maven                         |
| Logging               | SLF4J + Logback              |

## Kafka Configuration Summary

| Parameter                 | Value                              |
|---------------------------|------------------------------------|
| Bootstrap Server          | localhost:9092                    |
| Topic Name                | order_created                     |
| Consumer Group            | notification-service-group        |
| Key Deserializer          | StringDeserializer                |
| Value Deserializer        | JsonDeserializer                  |
| Auto Offset Reset         | earliest                          |
| Acknowledgment Mode       | Manual                            |
| Auto Commit               | false                             |

## Error Handling Strategy

```
┌─────────────────────┐
│  Message Received   │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  Process Message    │
└──────────┬──────────┘
           │
           ├─── Success ───▶ Acknowledge ───▶ Commit Offset
           │
           └─── Failure ───▶ Don't Acknowledge ───▶ Retry
                                                     (Kafka redelivers)
```

## Deployment Checklist

- [x] Kafka and Zookeeper running
- [x] Order Service running (port 8080)
- [x] Notification Service running (port 8081)
- [x] Topic "order_created" exists (auto-created)
- [x] Consumer group configured
- [x] Dependencies installed (mvn install)

## Testing Verification

✅ Create order via REST API
✅ Check Order Service logs (event published)
✅ Check Kafka topic (message exists)
✅ Check Notification Service console (email simulation)
✅ Verify manual acknowledgment (offset committed)

---

**Status: ✅ COMPLETE AND READY TO USE**
