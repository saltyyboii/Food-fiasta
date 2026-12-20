🍕 Food Fiesta

A food-delivery platform built with Spring Boot 3, Java 21, MySQL and React.

Customers browse menus, add items to a cart and place orders. Admins manage food items and orders. Orders are routed to the nearest available driver through an event-driven pipeline, with live status updates over WebSockets.

Features
Ordering: browse the menu, manage a cart, place and track orders
Admin console: add, edit and delete food items; manage orders
Geospatial search: find restaurants near a location, sorted by distance
Order lifecycle: PLACED → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED (or CANCELLED)
Smart routing: checkout publishes an event to Kafka; a consumer assigns the nearest available driver
Live tracking: driver location and order status pushed over STOMP WebSockets
Delivery estimates: distance and preparation time, optionally enriched with Spring AI
Security: Spring Security, BCrypt password hashing, Google OAuth2 login
Resilience: Resilience4j circuit breaker around external map/routing calls
API docs: interactive Swagger UI
Tech Stack
Layer Technology
Backend Java 21, Spring Boot 3.4.2, Spring MVC, Spring Data JPA
Frontend React (Vite), Axios, React Router
Database MySQL 8, Hibernate Spatial, Flyway migrations
Cache / geo Redis (driver locations)
Messaging Apache Kafka (order routing)
Real-time Spring WebSocket (STOMP + SockJS)
AI Spring AI (OpenAI) for delivery-time estimates
Security Spring Security, Google OAuth2, BCrypt
Resilience Resilience4j
API docs springdoc-openapi (Swagger UI)
Build Maven
