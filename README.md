#Event-Driven Order Management System

A microservices-based order processing system built with **Java, Spring Boot, Apache Kafka, MySQL, and Docker**.Services communicate asynchronously over Kafka with isolated databases to handle order placement, transactional stock reservation and customer notifications.

##Architecture

```text
Client (REST)
   │
   ▼
order-service(8081) ──► MySQL(order_service_db)
   │
   │  publishes OrderPlacedEvent
   ▼
[Apache Kafka : 9092]
   │
   ▼
inventory-service(8082) ──► MySQL(inventory_service_db)
   │
   │  publishes InventoryEvent(RESERVED / OUT_OF_STOCK)
   ▼
[Apache Kafka : 9092]
   │
   ▼
notification-service(8083) ──► Logs confirmation / out-of-stock alert
