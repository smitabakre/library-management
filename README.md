# Library Management System — Spring Boot Microservices

## Services

| Service        | Port | Role                                        |
|----------------|------|---------------------------------------------|
| api-gateway    | 8080 | Single entry point, routes to downstream    |
| book-service   | 8081 | Books, borrows, purchase orders             |
| vendor-service | 8082 | Async Kafka consumer, vendor order tracking |

## Infrastructure

| Component  | Port | Purpose            |
|------------|------|--------------------|
| PostgreSQL  | 5432 | Shared database    |
| Kafka       | 9092 | Async event bus    |
| Zookeeper   | 2181 | Kafka coordination |

## Run with Docker

```bash
docker-compose up --build
```

## Key API Flows

### 1. User searches for a book
```
GET http://localhost:8080/api/books?q=gatsby&genre=FICTION
```

### 2. User borrows a book (7-day limit)
```
POST http://localhost:8080/api/borrows
{ "userId": "user123", "bookId": "<uuid>" }
```
- Returns borrow record with `dueDate` = today + 7 days  
- If unavailable → 409 with `nextReturnDate` for Admin to relay

### 3. Admin checks availability
```
GET http://localhost:8080/api/books/{bookId}/availability
```

### 4. Admin raises purchase order → async Kafka event
```
POST http://localhost:8080/api/purchase-orders
{ "bookId": "<uuid>", "vendorId": "<uuid>", "quantity": 2 }
```
Returns **202 Accepted** immediately. Vendor Service picks up the
`purchase_order.created` Kafka event independently.

### 5. Vendor views & ships order
```
GET http://localhost:8080/api/vendors/orders
PUT http://localhost:8080/api/vendors/orders/{orderId}/ship
```

### 6. Vendor confirms delivery → adds book copies to inventory
```
POST http://localhost:8080/api/purchase-orders/{orderId}/deliver?copiesReceived=2
```

## Async Flow Diagram

```
Admin → POST /api/purchase-orders
           │
    [book-service]
           │ saves PurchaseOrder (PENDING)
           │ publishes event ──────────────────────────────────────►  Kafka
           │                                                           │
    Returns 202 immediately                                    [vendor-service]
                                                                       │ consumes event
                                                                       │ saves VendorOrder (RECEIVED)
                                                                       │ ... processes async ...
                                                                       │
                                                               Vendor ships books
                                                                       │
                                              POST /api/purchase-orders/{id}/deliver
                                                                       │
                                                               [book-service]
                                                                       │ marks order DELIVERED
                                                                       │ adds BookCopy rows (AVAILABLE)
```
