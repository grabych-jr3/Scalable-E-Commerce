# Scalable E-Commerce Platform
This project was proposed by [roadmap.sh](https://roadmap.sh/projects/scalable-ecommerce-platform)

Scalable E-Commerce platform is a microservices-based application for managing an online store. It handles different aspects such as product catalog management, user authentication, shopping cart, payment processing and order management.

## Features
+ User authentication using JWT
+ Product catalog management
+ Shopping cart functionality
+ Order processing
+ Stripe payment integration
+ API Gateway
+ Service Registry

## Architecture
The application consists of the following microservices:
1. Service Registry - keeps track of all microservices
2. API Gateway - entry point of the application. Handles all client's requests and directs them to the appropriate microservice
3. User Service - responsible for user registration and authentication
4. Product Service - product catalog managemnt
5. Cart Service - user shopping cart managemnt
6. Order Service - order management
7. Payment Service - payment processing

## Tech Stack
### Backend
+ Java 21
+ Spring Boot
+ Spring Security
+ Spring Data Jpa
+ Hibernate

### Databases
+ PostgreSQL

### Infrastructure
+ Docker
+ Docker Compose
+ Spring Cloud

### Payments
+ Stripe

### Cache
+ Redis

### Build Tools
+ Maven

## How to run
1. Clone this repository
``` bash
git clone https://github.com/grabych-jr3/Scalable-E-Commerce.git
cd Scalable-E-Commerce
```
2. Build all services
``` bash
mvn clean package
```
3. Run via Docker Compose
``` bash
docker compose up --build
```
4. Connect to the Stripe webhook
``` bash
stripe listen --forward-to http://localhost:8080/api/payments/webhooks/stripe
```
