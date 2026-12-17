# E-Bookstore Capstone: Step-by-Step Implementation & AI Agent Guide

This comprehensive guide details the step-by-step development process of the **E-Bookstore Platform** using the **IBM BOB Agentic IDE** as instructed in the Capstone presentation (`AI Specialist - Cloud FullStack - Capstone instructions.pptx.pptx`).

---

## Table of Contents
1. [Step 1: Wireframe & Customer Journey Analysis](#step-1-wireframe--customer-journey-analysis-slides-3-10)
2. [Step 2: Architecture & Data Model Design](#step-2-architecture--data-model-design-slide-4--11)
3. [Step 3: OpenAPI 3.0 REST Specification Generation](#step-3-openapi-30-rest-specification-generation-slide-11--12)
4. [Step 4: Spring Boot Backend Application Implementation](#step-4-spring-boot-backend-application-implementation-slide-11--12)
5. [Step 5: Database Configuration & Migration Scripts (PostgreSQL / H2)](#step-5-database-configuration--migration-scripts-slide-11--12)
6. [Step 6: Frontend E-Commerce Web Application Development](#step-6-frontend-e-commerce-web-application-development-slides-5-10)
7. [Step 7: AI-Augmented Testing & Verification Suite](#step-7-ai-augmented-testing--verification-suite-slide-11--12)
8. [Step 8: Local & Cloud Deployment Instructions (AWS ROSA / IBM ROKS)](#step-8-local--cloud-deployment-instructions-slide-11--12)
9. [Step 9: Git Check-In & Manager Review Checklist](#step-9-git-check-in--manager-review-checklist-slide-12)

---

## Step 1: Wireframe & Customer Journey Analysis (Slides 3-10)

### Objective
Examine all wireframes from Slide 3 to Slide 10 and identify the 12 core customer journeys and functional requirements.

### Analyzed Customer Journeys
1. **User Authentication (Slides 3 & 5)**: Login/Registration with JWT tokens, session persistence, customer role management.
2. **Product Catalog & Category Selection (Slides 3, 5, 6)**: Category navigation (AI & Data Science, Cloud & DevOps, Software Engineering, Cybersecurity, Business).
3. **Brand / Publisher Browsing (Slide 3 & 6)**: Multi-publisher filtering (O'Reilly, Manning, Packt, Addison-Wesley, No Starch, Wiley).
4. **Tentative Delivery Date Tagging (Slide 3 & 7)**: Dynamic calculation and display of estimated delivery dates (e.g., "Get it by Dec 19, 2026") on catalog cards and product details.
5. **Related Products Cross-Sell Strip (Slide 3 & 6)**: Automatic retrieval of related books in the same category or authored by the same writer.
6. **Shopping Basket / Cart Management (Slide 7)**: Slide-over drawer and cart operations (add, update quantity, remove, subtotal, 8% tax calculation, free shipping on orders over $50).
7. **Personalized Recommendations Based on Order History (Slide 3 & 7)**: AI-driven recommendation engine analyzing past purchases to suggest complementary books.
8. **Delivery Address Selection (Slide 8)**: Selecting saved delivery addresses or adding new shipping addresses during checkout.
9. **Gift Points & Loyalty Discount Redemption (Slide 8)**: Earning 1 point per $1 spent; redeeming points at $0.10/point discount during checkout.
10. **Multi-Option Payment Gateways (Slide 9)**: Credit Card, Debit Card, Net Banking, UPI/QR Code, and Digital Wallets.
11. **Payment Confirmation & Purchase Completion Screen (Slide 10)**: Order summary receipt with Order Number, Transaction ID, and estimated delivery dates.
12. **Order History with 'Buy It Again' & 48-Hour Order Cancellation (Slide 3, 6, 10)**:
    - **Buy It Again**: One-click re-ordering of past order items directly into the active shopping basket.
    - **48-Hour Order Cancellation**: Real-time eligibility countdown permitting cancellation within 48 hours of order creation, issuing a 100% refund, replenishing book stock, and restoring any redeemed loyalty gift points.

---

## Step 2: Architecture & Data Model Design (Slide 4 & 11)

### Objective
Design the relational data model, ER diagram, and clean layered architecture (Presentation, API/Security, Service, Persistence).

### Data Entities Implemented
- **`User`**: Customer account credentials, name, phone, role, creation timestamp.
- **`Category`**: Category hierarchy with icons and slugs.
- **`Brand`**: Publisher details, code, country, website.
- **`Book`**: Title, author, ISBN, description, price, rating, reviews count, stock quantity, cover image URL, publication year, delivery estimate days.
- **`CartItem`**: User-to-book basket association with quantities.
- **`Address`**: Recipient shipping information, default flags.
- **`GiftPoints`**: Loyalty points ledger with balance and update timestamps.
- **`Order`**: Order header with order number, address link, subtotal, points redeemed, discount amount, tax amount, shipping fee, total amount, status, order date, and estimated delivery date.
- **`OrderItem`**: Order line items capturing snapshot unit price, quantity, and total item price.
- **`Payment`**: Transaction ID, payment gateway method, amount, status, payment timestamp.

### Document Created
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) contains the full architecture specifications and Mermaid entity-relationship diagrams.

---

## Step 3: OpenAPI 3.0 REST Specification Generation (Slide 11 & 12)

### Objective
Generate a complete, enterprise-grade OpenAPI 3.0 (Swagger) specification defining all endpoints, schemas, parameters, and error models.

### Generated API Endpoints Summary

| Tag | HTTP Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/auth/register` | Register new customer account |
| **Auth** | `POST` | `/api/auth/login` | Authenticate with email/password and obtain JWT |
| **Catalog** | `GET` | `/api/books` | Search and filter books by category, brand, price |
| **Catalog** | `GET` | `/api/books/{id}` | Get single book details and tentative delivery date |
| **Catalog** | `GET` | `/api/books/{id}/related` | Get related books in same category |
| **Catalog** | `GET` | `/api/categories` | List all product categories |
| **Catalog** | `GET` | `/api/brands` | List all publishers and brands |
| **Basket** | `GET` | `/api/cart` | View current user shopping cart |
| **Basket** | `POST` | `/api/cart/items` | Add book to basket |
| **Basket** | `PUT` | `/api/cart/items/{id}` | Update quantity of cart item |
| **Basket** | `DELETE`| `/api/cart/items/{id}` | Remove item from cart |
| **Address** | `GET` | `/api/addresses` | List saved shipping addresses |
| **Address** | `POST` | `/api/addresses` | Add new shipping address |
| **Loyalty** | `GET` | `/api/gift-points` | View gift points balance & monetary value |
| **Orders** | `POST` | `/api/orders/checkout` | Process order checkout with points & payment |
| **Orders** | `GET` | `/api/orders` | Fetch order history with 48h cancel status |
| **Orders** | `GET` | `/api/orders/{id}` | Fetch full order details |
| **Orders** | `POST` | `/api/orders/{id}/cancel` | **Cancel order within 48h window** |
| **Orders** | `POST` | `/api/orders/{id}/buy-again` | **Re-add past order to active basket** |
| **AI Recs** | `GET` | `/api/recommendations/user/{id}` | **Get AI recommendations from order history** |

### Files Created
- [`docs/OPENAPI_SPEC.yaml`](docs/OPENAPI_SPEC.yaml) (OpenAPI 3.0 YAML Specification)
- [`docs/API_TESTING_COLLECTION.json`](docs/API_TESTING_COLLECTION.json) (Postman / Insomnia API Collection)

---

## Step 4: Spring Boot Backend Application Implementation (Slide 11 & 12)

### Objective
Implement the complete backend service using **Spring Boot 3.2.0, Java 17, Spring Data JPA, Spring Security with JWT, and Springdoc OpenAPI**.

### Key Backend Components
- **Configuration**:
  - [`SecurityConfig.java`](backend/src/main/java/com/ebookstore/config/SecurityConfig.java): Stateless JWT authentication filter, CORS configuration.
  - [`OpenApiConfig.java`](backend/src/main/java/com/ebookstore/config/OpenApiConfig.java): Swagger 3 UI setup.
  - [`JwtUtils.java`](backend/src/main/java/com/ebookstore/config/JwtUtils.java): Secure HMAC-SHA256 JWT generator and parser.
- **REST Controllers**:
  - `AuthController`, `BookController`, `CategoryController`, `BrandController`, `CartController`, `AddressController`, `GiftPointsController`, `OrderController`, `RecommendationController`.
- **Business Services**:
  - `OrderService`: Implements order creation, stock deduction, loyalty points discount, **48-hour cancellation logic**, and **Buy It Again** cart population.
  - `RecommendationService`: Analyzes user order history categories and suggests top-rated technical literature.
  - `CartService`: Calculates subtotals, tax rates, and free shipping thresholds.

---

## Step 5: Database Configuration & Migration Scripts (Slide 11 & 12)

### Objective
Create production-grade PostgreSQL DDL/DML scripts and H2 in-memory configurations for zero-setup local execution.

### Database Files Created
1. `backend/src/main/resources/schema.sql`: Dual PostgreSQL / H2 compatible DDL.
2. `backend/src/main/resources/data.sql`: Seed data with 10 technical books, categories, publishers, test users, default addresses, gift points balance, and historical orders.
3. `database/postgresql-schema.sql`: PostgreSQL DDL with foreign keys and performance indexes.
4. `database/postgresql-seed.sql`: Production seed data.

---

## Step 6: Frontend E-Commerce Web Application Development (Slides 5-10)

### Objective
Build a modern, responsive Single Page Application (SPA) implementing all customer journeys from Slides 3 to 10.

### Features & Customer Journeys Implemented in UI
- **Catalog & Search (`frontend/index.html`)**:
  - Category dropdown and search input with instant matching.
  - Publisher / Brand multi-filtering (O'Reilly, Manning, Packt, Addison-Wesley, No Starch, Wiley).
  - Price slider and sorting (Featured, Highest Rated, Price: Low-to-High, Price: High-to-Low).
  - Book cards displaying cover images, ratings, reviews, prices, and **Tentative Delivery Date tags** ("Get it by Dec 19, 2026").
- **Product Details & Related Items Modal**:
  - High-res preview, delivery estimator, quantity selector, and **Related Books selection carousel**.
- **Shopping Basket Drawer (`frontend/js/app.js`)**:
  - Slide-out drawer with quantity controls, subtotal, 8% tax calculation, free shipping indicator, and checkout button.
- **Checkout & Payment Flow**:
  - Delivery address book with option to add new shipping addresses.
  - **Gift points redemption slider** ($0.10 discount per point).
  - **Payment methods**: Credit Card, Debit Card, Net Banking, UPI, and Digital Wallet.
- **Order Confirmation Receipt**:
  - Order number, Transaction ID, delivery estimation, and **48-hour order cancellation notice**.
- **Order History & Management View**:
  - Status badges (`CONFIRMED`, `DELIVERED`, `CANCELED`).
  - **"Buy It Again" button**: 1-click re-adds all order items to active basket.
  - **"Cancel Order (Within 48h)" button**: Displays remaining cancellation hours and processes instant refund and points restoration.

---

## Step 7: AI-Augmented Testing & Verification Suite (Slide 11 & 12)

### Objective
Provide automated unit tests, controller MockMvc integration tests, service tests, and API testing collections.

### Implemented Test Suites
1. **`BookControllerTest.java`**: Validates catalog retrieval, category filters, and delivery date tag responses.
2. **`OrderControllerTest.java`**: Validates checkout, order history retrieval, and 48-hour cancellation REST endpoints.
3. **`OrderServiceTest.java`**: Tests business logic for gift points calculation, stock deduction, and cancellation refund/points restoration.
4. **`docs/API_TESTING_COLLECTION.json`**: Postman/Insomnia collection with automated assertions.

---

## Step 8: Local & Cloud Deployment Instructions (Slide 11 & 12)

### Running Locally with Embedded Database (Zero Setup)
```bash
# Navigate to backend directory
cd backend

# Build project with Maven
mvn clean install

# Start Spring Boot application
mvn spring-boot:run
```
- Open `http://localhost:8080/` to use the full application.
- Open `http://localhost:8080/swagger-ui.html` for interactive OpenAPI Swagger documentation.
- Open `http://localhost:8080/h2-console` to inspect the database.

### Running with PostgreSQL Database
1. Create PostgreSQL database:
```sql
psql -U postgres -f database/postgresql-schema.sql
psql -U postgres -d ebookstoredb -f database/postgresql-seed.sql
```
2. Start Spring Boot with PostgreSQL profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Cloud Deployment (AWS ROSA / IBM ROKS / Kubernetes)
Docker containerization and Kubernetes manifests can be deployed using:
```bash
docker build -t ebookstore-backend:1.0.0 ./backend
```

---

## Step 9: Git Check-In & Manager Review Checklist (Slide 12)

### Git Commands Workflow
```bash
# 1. Initialize Git repository
git init

# 2. Create feature branch
git checkout -b feature/api-implementation

# 3. Stage all files
git add .

# 4. Commit changes
git commit -m "Implement Spring Boot API and FullStack E-Commerce Website for Capstone"

# 5. Push to remote repository
git push origin feature/api-implementation
```

### Capstone Review Checklist
- [x] Wireframe customer journeys analyzed (Slides 3-10)
- [x] High-level architecture & PostgreSQL ER data model created (Slide 4, 11)
- [x] OpenAPI 3.0 specification generated (Slide 11, 12)
- [x] Spring Boot backend with clean architecture & REST controllers implemented (Slide 11, 12)
- [x] Database DDL and seed scripts for PostgreSQL and H2 created (Slide 11, 12)
- [x] Responsive Frontend SPA with Catalog, Cart, Checkout, Gift Points, Buy It Again, and 48h Cancellation developed (Slides 5-10)
- [x] Unit and MockMvc test suites written (Slide 11, 12)
- [x] Insomnia/Postman collection provided (Slide 12)
- [x] Step-by-step README and instructions ready for Manager review (Slide 12)
