# E-Bookstore System Architecture & Data Model Design

## 1. Executive Summary
This document specifies the technical architecture, data model, and API design for the **AI Specialist Capstone E-Bookstore Platform**, built following the instructions and customer journeys defined in the Capstone presentation.

The platform provides an end-to-end e-commerce solution for browsing, searching, selecting, purchasing, and managing book orders with features such as order history, buy-it-again, 48-hour order cancellation, gift points redemption, and order-history-based recommendation engine.

---

## 2. Customer Journey Mapping (Slides 3–10)

```mermaid
graph TD
    A[1. Landing & Home Page] --> B[2. User Authentication / Login]
    B --> C[3. Product Catalog & Category Browsing]
    C --> D[4. Filter by Brand/Publisher & Price]
    C --> E[5. Product Details & Delivery Estimation]
    E --> F[6. Related Product Recommendations]
    E --> G[7. Add to Shopping Basket / Cart]
    G --> H[8. Shopping Cart & Quantity Updates]
    H --> I[9. Delivery Address Selection / Entry]
    I --> J[10. Payment Method & Gift Points Redemption]
    J --> K[11. Payment Processing & Confirmation]
    K --> L[12. Order Confirmation Screen]
    L --> M[13. Order History & Tracking]
    M --> N[14. 'Buy It Again' Instant Re-order]
    M --> O[15. Cancel Order within 48 Hours]
```

### Customer Journey Matrix

| Journey Stage | Key User Actions | Technical Endpoints & Logic |
| :--- | :--- | :--- |
| **1. Auth & Profile** | Login, Registration, JWT session, View Profile, View Gift Points Balance | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/users/profile` |
| **2. Catalog & Discovery** | Browse categories, Filter by publisher/brand, Search by title/author/ISBN | `GET /api/books`, `GET /api/categories`, `GET /api/brands`, `GET /api/books/search` |
| **3. Product Details** | View book info, Stock status, Estimated delivery date calculator, Related items | `GET /api/books/{id}`, `GET /api/books/{id}/related` |
| **4. Shopping Cart** | Add to basket, Update quantity, Remove item, Cart summary calculation | `GET /api/cart`, `POST /api/cart/items`, `PUT /api/cart/items/{id}`, `DELETE /api/cart/items/{id}` |
| **5. Recommendations** | Personalized book recommendations based on past order history | `GET /api/recommendations/user/{userId}` |
| **6. Checkout & Address** | Select existing address or add new shipping address | `GET /api/addresses`, `POST /api/addresses` |
| **7. Payment & Loyalty** | Redeem reward points discount, Select payment gateway (Card, UPI, NetBanking) | `POST /api/orders/calculate-total`, `POST /api/orders/checkout` |
| **8. Order Management** | Order confirmation receipt, View past orders, Buy it again, 48-hour cancellation | `GET /api/orders`, `GET /api/orders/{id}`, `POST /api/orders/{id}/cancel`, `POST /api/orders/{id}/buy-again` |

---

## 3. High-Level Architecture (Slide 4 & 11)

```mermaid
graph LR
    subgraph Presentation_Layer [Frontend Layer]
        UI[Single Page Application HTML5 / CSS3 / Vanilla JS ES6+]
        Vibe[Interactive UI Components / Cart / Checkout Modal]
    end

    subgraph API_Gateway_Security [API & Security Layer]
        CORS[CORS Filter]
        JWT[JWT / Token Authentication]
        Swagger[OpenAPI 3.0 / Swagger UI]
    end

    subgraph Service_Layer [Spring Boot Backend Application]
        AuthCtrl[Auth Controller]
        BookCtrl[Book & Catalog Controller]
        CartCtrl[Cart Controller]
        OrderCtrl[Order & Checkout Controller]
        RecCtrl[Recommendation Controller]
        UserCtrl[User & Address Controller]
        
        AuthSvc[Auth Service]
        BookSvc[Book Service]
        CartSvc[Cart Service]
        OrderSvc[Order Service]
        RecSvc[Recommendation Engine Service]
    end

    subgraph Data_Layer [Persistence & Database Layer]
        JPA[Spring Data JPA / Hibernate ORM]
        Postgres[(PostgreSQL Database / H2 Engine)]
    end

    UI --> API_Gateway_Security
    API_Gateway_Security --> Service_Layer
    Service_Layer --> Data_Layer
```

---

## 4. Entity-Relationship Data Model

```mermaid
erDiagram
    USERS ||--o{ ADDRESSES : "has"
    USERS ||--o{ ORDERS : "places"
    USERS ||--o{ CART_ITEMS : "maintains"
    USERS ||--|| GIFT_POINTS : "owns"
    CATEGORIES ||--o{ BOOKS : "classifies"
    BRANDS ||--o{ BOOKS : "publishes"
    BOOKS ||--o{ CART_ITEMS : "referenced_in"
    BOOKS ||--o{ ORDER_ITEMS : "included_in"
    ORDERS ||--o{ ORDER_ITEMS : "contains"
    ORDERS ||--|| PAYMENTS : "paid_via"
    ORDERS ||--o{ ADDRESSES : "ships_to"

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar phone
        varchar role
        timestamp created_at
    }

    CATEGORIES {
        bigint id PK
        varchar name UK
        varchar slug
        varchar description
        varchar icon_class
    }

    BRANDS {
        bigint id PK
        varchar name UK
        varchar code
        varchar country
        varchar website
    }

    BOOKS {
        bigint id PK
        varchar title
        varchar author
        varchar isbn UK
        text description
        decimal price
        decimal rating
        int reviews_count
        int stock_quantity
        varchar cover_image_url
        int publication_year
        varchar delivery_estimate_days
        bigint category_id FK
        bigint brand_id FK
    }

    CART_ITEMS {
        bigint id PK
        bigint user_id FK
        bigint book_id FK
        int quantity
        timestamp added_at
    }

    ORDERS {
        bigint id PK
        varchar order_number UK
        bigint user_id FK
        bigint shipping_address_id FK
        decimal subtotal
        decimal discount_amount
        decimal tax_amount
        decimal shipping_fee
        decimal total_amount
        int points_redeemed
        varchar status
        timestamp order_date
        timestamp estimated_delivery_date
        boolean can_cancel
    }

    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint book_id FK
        varchar book_title
        decimal unit_price
        int quantity
        decimal total_price
    }

    PAYMENTS {
        bigint id PK
        bigint order_id FK
        varchar payment_method
        varchar transaction_id UK
        decimal amount
        varchar status
        timestamp payment_date
    }

    GIFT_POINTS {
        bigint id PK
        bigint user_id FK
        int balance
        timestamp last_updated
    }

    ADDRESSES {
        bigint id PK
        bigint user_id FK
        varchar recipient_name
        varchar street_address
        varchar city
        varchar state
        varchar postal_code
        varchar country
        varchar phone
        boolean is_default
    }
```

---

## 5. Order 48-Hour Cancellation Rule Logic
According to Slide 3 and Slide 10:
- Every completed order records `order_date = CURRENT_TIMESTAMP`.
- The cancellation window is active if `DATEDIFF('hour', order_date, CURRENT_TIMESTAMP) <= 48` and order status is `CONFIRMED` or `PROCESSING`.
- If canceled, order status transitions to `CANCELED`, any redeemed gift points are credited back to the user account, book stock is replenished, and payment refund is initiated.
