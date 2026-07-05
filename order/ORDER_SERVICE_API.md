# Order Service API Documentation

## Overview
Complete REST API for managing orders in a microservices architecture with Kafka integration for notifications.

## Base URL
```
http://localhost:8080/api/order
```

## Endpoints

### 1. Create Order
**POST** `/api/order/create`

Creates a new order with automatic order number generation and total amount calculation.

**Request Body:**
```json
{
  "productName": "Laptop",
  "quantity": 2,
  "price": 999.99,
  "customerId": 1
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "orderNumber": "ORD-1001",
  "productName": "Laptop",
  "quantity": 2,
  "price": 999.99,
  "totalAmount": 1999.98,
  "orderStatus": "CREATED",
  "customerId": 1,
  "customerName": "John Doe",
  "createdDate": "2026-07-04T02:00:00"
}
```

---

### 2. Get Order by ID
**GET** `/api/order/{orderId}`

Retrieves order details by order ID.

**Response (200 OK):**
```json
{
  "id": 1,
  "orderNumber": "ORD-1001",
  "productName": "Laptop",
  "quantity": 2,
  "price": 999.99,
  "totalAmount": 1999.98,
  "orderStatus": "CREATED",
  "customerId": 1,
  "customerName": "John Doe",
  "createdDate": "2026-07-04T02:00:00"
}
```

---

### 3. Get Order by Order Number
**GET** `/api/order/order-number/{orderNumber}`

Retrieves order details by unique order number.

**Example:** `GET /api/order/order-number/ORD-1001`

**Response (200 OK):** Same as Get Order by ID

---

### 4. Get All Orders
**GET** `/api/order`

Retrieves all orders in the system.

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "orderNumber": "ORD-1001",
    "productName": "Laptop",
    "quantity": 2,
    "price": 999.99,
    "totalAmount": 1999.98,
    "orderStatus": "CREATED",
    "customerId": 1,
    "customerName": "John Doe",
    "createdDate": "2026-07-04T02:00:00"
  },
  ...
]
```

---

### 5. Get Orders by Customer ID
**GET** `/api/order/customer/{customerId}`

Retrieves all orders for a specific customer.

**Example:** `GET /api/order/customer/1`

**Response (200 OK):** Array of order objects

---

### 6. Get Orders by Status
**GET** `/api/order/status/{orderStatus}`

Retrieves all orders with a specific status.

**Valid Order Statuses:**
- `CREATED`
- `PAYMENT_PENDING`
- `PAID`
- `SHIPPED`
- `DELIVERED`
- `CANCELED`

**Example:** `GET /api/order/status/CREATED`

**Response (200 OK):** Array of order objects

---

### 7. Update Order Status
**PUT** `/api/order/{orderId}/status`

Updates the status of an order with validation for proper status transitions.

**Request Body:**
```json
{
  "orderStatus": "PAYMENT_PENDING"
}
```

**Status Transition Rules:**
- `CREATED` → `PAYMENT_PENDING` or `CANCELED`
- `PAYMENT_PENDING` → `PAID` or `CANCELED`
- `PAID` → `SHIPPED` or `CANCELED`
- `SHIPPED` → `DELIVERED`
- `CANCELED` → Cannot be changed
- `DELIVERED` → Cannot be changed

**Response (200 OK):** Updated order object

---

### 8. Cancel Order
**PUT** `/api/order/{orderId}/cancel`

Cancels an order. Cannot cancel delivered orders.

**Response (200 OK):**
```json
{
  "id": 1,
  "orderNumber": "ORD-1001",
  "orderStatus": "CANCELED",
  ...
}
```

---

### 9. Delete Order
**DELETE** `/api/order/{orderId}`

Deletes an order. Only orders with `CREATED` or `CANCELED` status can be deleted.

**Response (204 No Content)**

---

## Error Responses

### 400 Bad Request - Validation Error
```json
{
  "timestamp": "2026-07-04T02:00:00",
  "message": "Validation failed",
  "errors": {
    "productName": "Product name is required",
    "quantity": "Quantity must be at least 1"
  },
  "status": 400
}
```

### 400 Bad Request - Business Logic Error
```json
{
  "timestamp": "2026-07-04T02:00:00",
  "message": "Cannot cancel a delivered order",
  "status": 400
}
```

### 404 Not Found
```json
{
  "timestamp": "2026-07-04T02:00:00",
  "message": "Order not found with ID: 123",
  "status": 404
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2026-07-04T02:00:00",
  "message": "An error occurred while processing your request",
  "details": "Error details...",
  "status": 500
}
```

---

## Features

### ✅ Complete CRUD Operations
- Create, Read, Update, Delete orders
- Multiple search/filter options

### ✅ Validation
- Request validation with Jakarta Bean Validation
- Business logic validation
- Status transition validation

### ✅ Exception Handling
- Global exception handler
- Structured error responses
- Appropriate HTTP status codes

### ✅ Kafka Integration
- Order creation notifications
- Status update notifications
- Order cancellation notifications

### ✅ Data Integrity
- Transaction management
- Automatic timestamp tracking
- Order number generation
- Total amount calculation

### ✅ Customer Validation
- Verifies customer exists before creating order
- Includes customer details in responses

---

## Technologies Used
- Spring Boot 3.5.16
- Spring Data JPA
- Spring Validation
- Spring Kafka
- PostgreSQL
- Lombok
- Java 21
