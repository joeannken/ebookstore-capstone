# AI Specialist Capstone Project: FullStack E-Bookstore Platform

> **Cloud FullStack AI Specialist Capstone Project**  
> Developed using Agentic AI development workflows with **IBM BOB**.

---

## 🌟 Executive Summary
This repository contains the complete frontend and backend implementation of an **E-Commerce Bookstore Platform** developed in accordance with the Capstone instructions (`AI Specialist - Cloud FullStack - Capstone instructions.pptx.pptx`).

The platform fulfills all 12 customer journeys and wireframe specifications across Slides 3 to 11, including:
- **Authentication**: Customer registration and login with JWT session tokens.
- **Product Catalog**: Multi-category navigation, Brand/Publisher filtering (O'Reilly, Manning, Packt, Addison-Wesley, No Starch, Wiley), price slider, and instant search.
- **Tentative Delivery Dates**: Real-time delivery date tags on all book cards (e.g. *"Get it by Dec 19, 2026"*).
- **Related Products**: Cross-selling carousel for related titles in the same category.
- **Shopping Basket / Cart**: Slide-out drawer with quantity controls, subtotal, tax calculation, and free shipping over $50.
- **Personalized AI Recommendations**: Engine analyzing user past order history to recommend top-rated technical literature.
- **Delivery Address Management**: Saved address book and inline new address creation.
- **Loyalty & Gift Points**: Earning reward points on purchases and redeeming points ($0.10 discount/point) at checkout.
- **Multi-Option Payments**: Credit Card, Debit Card, Net Banking, UPI/QR, and Digital Wallets.
- **Order Confirmation & Tracking**: Clean receipt with Order Number, Transaction ID, and delivery estimations.
- **Order History & Management**:
  - 🔄 **"Buy It Again"**: One-click re-ordering of past order items directly into the active cart.
  - ⏱️ **"48-Hour Order Cancellation"**: Active cancellation window allowing order cancellation within 48 hours for a 100% refund, stock replenishment, and gift points restoration.

---

## 📁 Repository Structure

```
├── README.md                           # Master Project Guide & Overview
├── docs/
│   ├── STEP_BY_STEP_GUIDE.md           # Step-by-step documentation detailing each development phase
│   ├── ARCHITECTURE.md                 # System Architecture & Entity-Relationship Data Model
│   ├── OPENAPI_SPEC.yaml               # OpenAPI 3.0 (Swagger) Specification
│   └── API_TESTING_COLLECTION.json     # Postman / Insomnia Automated Test Collection
├── backend/                            # Spring Boot 3.2.0 Java Backend Service
│   ├── pom.xml                         # Maven dependencies & build configuration
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ebookstore/
│   │   │   │   ├── EBookstoreApplication.java
│   │   │   │   ├── config/             # Security, JWT, CORS, OpenAPI configs
│   │   │   │   ├── controller/         # REST API Controllers
│   │   │   │   ├── dto/                # Request & Response Data Transfer Objects
│   │   │   │   ├── entity/             # JPA Relational Entities
│   │   │   │   ├── exception/          # Global Exception Handlers
│   │   │   │   ├── repository/         # Spring Data JPA Repositories
│   │   │   │   └── service/            # Core Business Logic & AI Recommendations
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       ├── application-postgres.properties
│   │   │       ├── schema.sql          # Dual PostgreSQL / H2 DDL
│   │   │       ├── data.sql            # Seed dataset (Books, Users, Categories, Orders)
│   │   │       └── static/             # Embedded Frontend SPA
│   │   └── test/                       # Unit & MockMvc Controller Test Suites
├── frontend/                           # Standalone Frontend Web Application
│   ├── index.html                      # Single Page Application HTML5
│   ├── css/styles.css                  # Responsive Modern CSS3 Design
│   └── js/
│       ├── app.js                      # SPA Router & Customer Journey Controller
│       ├── api.js                      # Backend API Client with Graceful Fallback
│       └── mock-data.js                # Embedded Dataset for Standalone Browser Preview
└── database/
    ├── postgresql-schema.sql           # PostgreSQL Production DDL & Indexes
    └── postgresql-seed.sql             # PostgreSQL Production DML Seed Data
```

---

## 🚀 Quick Start Guide

### Option 1: Standalone Browser Preview (Instant)
You can directly open [`frontend/index.html`](frontend/index.html) in any web browser.  
The application contains an embedded local data engine that supports all features (filtering, cart, gift points, checkout, order confirmation, Buy It Again, and 48-hour order cancellation) without requiring any server setup!

---

### Option 2: Running the Spring Boot Backend

#### Prerequisites
- Java 17+
- Maven 3.8+
- (Optional) PostgreSQL 13+

#### Build & Run
```bash
# 1. Navigate to backend directory
cd backend

# 2. Build the project
mvn clean install

# 3. Start the application
mvn spring-boot:run
```

Once started:
- **Web Application**: [`http://localhost:8080`](http://localhost:8080)
- **Interactive Swagger UI**: [`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html)
- **OpenAPI 3.0 JSON**: [`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs)
- **H2 Database Console**: [`http://localhost:8080/h2-console`](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:ebookstoredb`, user: `sa`, password: empty)

---

### Option 3: Running with PostgreSQL Database

```bash
# 1. Initialize PostgreSQL database
psql -U postgres -f database/postgresql-schema.sql
psql -U postgres -d ebookstoredb -f database/postgresql-seed.sql

# 2. Start Spring Boot with PostgreSQL profile
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

---

## 🧪 Testing & Verification

Run the automated test suite with Maven:
```bash
mvn test
```

### Test Coverage
- **`BookControllerTest.java`**: Tests catalog endpoints, category filtering, and delivery estimate metadata.
- **`OrderControllerTest.java`**: Tests order placement, order history, and 48-hour cancellation REST APIs.
- **`OrderServiceTest.java`**: Verifies business logic for points redemption, tax calculation, stock management, and refund workflows.
- **`docs/API_TESTING_COLLECTION.json`**: Ready to import into Insomnia / Postman.

---

## 📖 Step-by-Step Development Log
For the detailed step-by-step report of how each stage was developed with **IBM BOB**, see:
👉 [**`docs/STEP_BY_STEP_GUIDE.md`**](docs/STEP_BY_STEP_GUIDE.md)
