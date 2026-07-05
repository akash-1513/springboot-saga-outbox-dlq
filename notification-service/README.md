# Notification Service

## Overview
A simple Kafka consumer microservice that listens to `order_created` events and simulates sending email notifications to customers.

## Architecture
```
Order Service → Kafka Topic (order_created) → Notification Service → Console Output (Email Simulation)
```

## Features
- ✅ Consumes `order_created` events from Kafka
- ✅ Deserializes JSON to OrderCreatedEvent
- ✅ Simulates email sending with console output
- ✅ Manual acknowledgment for reliability
- ✅ Error handling with retry capability

## Prerequisites
- Java 21
- Apache Kafka (running on localhost:9092)
- Zookeeper (for Kafka)

## Configuration
**application.yaml:**
- Kafka Bootstrap Server: `localhost:9092`
- Consumer Group ID: `notification-service-group`
- Server Port: `8081`

## Running the Service

### 1. Start Kafka and Zookeeper
```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka
bin/kafka-server-start.sh config/server.properties
```

### 2. Start Notification Service
```bash
cd notification-service
mvn spring-boot:run
```

### 3. Create an Order in Order Service
```bash
curl -X POST http://localhost:8080/api/order/create \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Laptop",
    "quantity": 2,
    "price": 999.99,
    "customerId": 1
  }'
```

### 4. Check Console Output
You should see email notification logs like:

```
📨 Received order_created event from Kafka topic
Order Number: ORD-1001
Customer Email: john@example.com
============================================================
SENDING EMAIL NOTIFICATION
============================================================
To: john@example.com
Subject: Order Confirmation - ORD-1001
------------------------------------------------------------

Dear Customer,

Thank you for your order!

Order Details:
  Order Number: ORD-1001
  Product: Laptop
  Quantity: 2
  Price per unit: $999.99
  Total Amount: $1999.98

We will process your order shortly and keep you updated.

Best regards,
Order Processing Team
============================================================

✉️  Email sent to john@example.com for order ORD-1001

✅ Successfully processed and acknowledged order_created event for order: ORD-1001
```

## Event Structure

### OrderCreatedEvent
```json
{
  "orderNumber": "ORD-1001",
  "customerEmailId": "john@example.com",
  "totalAmount": 1999.98,
  "productName": "Laptop",
  "price": 999.99,
  "quantity": 2
}
```

## Project Structure
```
notification-service/
├── src/main/java/com/example/microservices/notification_service/
│   ├── NotificationServiceApplication.java
│   ├── config/
│   │   └── KafkaConsumerConfig.java
│   ├── constants/
│   │   └── KafkaTopics.java
│   ├── consumers/
│   │   └── OrderCreatedConsumer.java
│   ├── events/
│   │   └── OrderCreatedEvent.java
│   └── services/
│       ├── EmailService.java
│       └── NotificationService.java
├── src/main/resources/
│   └── application.yaml
└── pom.xml
```

## Error Handling
- Failed messages are not acknowledged and will be redelivered by Kafka
- Comprehensive logging for debugging
- Manual acknowledgment ensures at-least-once delivery

## Future Enhancements
- Real email integration (SMTP, SendGrid, AWS SES)
- SMS notifications
- Database logging for notification history
- Dead Letter Queue (DLQ) for failed messages
- Metrics and monitoring
