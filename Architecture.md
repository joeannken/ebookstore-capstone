# E-Bookstore: Simple Architecture

Derived from the six wireframes: the architecture overview, catalogue page, product/cart page, payment & purchase page, payment screen and purchase confirmation.

**Scope:** browse books, view book details, add to cart, view cart, checkout, payment, order confirmation.
**Out of scope:** authentication, notifications, recommendations, microservices, advanced enterprise features.

---

## 1. Functional Requirements

### Browse books
| ID | Requirement |
|----|-------------|
| FR-1 | The system shall list all books in a catalogue (cover, title, author, price). |
| FR-2 | The user shall be able to filter the catalogue by category. |
| FR-3 | The user shall be able to filter the catalogue by brand/publisher. |
| FR-4 | The user shall be able to search books by title or author. |

### View book details
| ID | Requirement |
|----|-------------|
| FR-5 | The user shall be able to open a book to see cover, title, author, description, price and stock status. |
| FR-6 | The details page shall show an "Add to Cart" action. |

### Cart
| ID | Requirement |
|----|-------------|
| FR-7 | The user shall be able to add a book to the cart with a quantity. |
| FR-8 | The user shall be able to view the cart with each line, quantity, line total and cart total. |
| FR-9 | The user shall be able to change a quantity or remove a line. |

### Checkout
| ID | Requirement |
|----|-------------|
| FR-10 | The user shall enter a delivery address (name, street, city, state, postal code, phone). |
| FR-11 | The user shall see an order summary (items, total) before paying. |
| FR-12 | The system shall reject checkout if the cart is empty or a book is out of stock. |

### Payment
| ID | Requirement |
|----|-------------|
| FR-13 | The user shall choose a payment option (credit card or debit card). |
| FR-14 | The system shall process the payment and record success or failure. |
| FR-15 | If payment fails, the order shall not be confirmed and the cart shall be kept. |

### Order confirmation
| ID | Requirement |
|----|-------------|
| FR-16 | On successful payment the system shall create the order and show a confirmation screen. |
| FR-17 | The confirmation shall show the order number, purchased books, amount paid and delivery address. |
| FR-18 | The system shall clear the cart and reduce book stock after a confirmed order. |

---

## 2. User Journey

```mermaid
flowchart LR
    A[Home / Catalogue] --> B[Filter by category or brand]
    B --> C[Select a book]
    C --> D[Book details]
    D --> E[Add to cart]
    E --> F[View cart]
    F --> G[Checkout: enter address]
    G --> H[Payment: choose card option]
    H -->|success| I[Order confirmation]
    H -->|failure| G
```

| Step | Screen (wireframe) | What the user does | What the system does |
|------|--------------------|--------------------|----------------------|
| 1 | Catalogue page | Picks a category or brand, browses covers | Returns the filtered list of books |
| 2 | Book details | Opens a book and reads the details | Returns one book |
| 3 | Book details | Clicks Add to Cart | Adds or updates a cart line |
| 4 | Cart | Reviews items, changes quantities | Recalculates totals |
| 5 | Payment & Purchase | Enters the delivery address and checks the summary | Validates address, cart and stock |
| 6 | Payment screen | Chooses credit or debit card and pays | Processes the payment, records the result |
| 7 | Purchase confirmation | Reads the confirmation message | Creates the order, reduces stock, clears the cart |

---

## 3. Backend Architecture

A single deployable application with four layers. One database. No message queues, no service-to-service calls.

```mermaid
flowchart TB
    UI[Web frontend<br/>HTML / CSS / JavaScript] -->|REST + JSON| C

    subgraph App[Backend application - Spring Boot]
        C[Controllers<br/>Book, Cart, Order, Payment] --> S[Services<br/>Catalog, Cart, Order, Payment]
        S --> R[Repositories<br/>Spring Data JPA]
    end

    S -->|simulated call| PG[Payment gateway<br/>mock]
    R --> DB[(Relational database)]
```

| Layer | Responsibility |
|-------|----------------|
| Controller | Receives HTTP requests, validates input, returns JSON and status codes. |
| Service | Business rules: cart totals, stock check, order creation, payment result. |
| Repository | Reads and writes the database. |
| Payment gateway | A mock that approves or declines a payment. Replaceable later. |

### Data model

```mermaid
erDiagram
    CATEGORY ||--o{ BOOK : contains
    BRAND ||--o{ BOOK : publishes
    CART ||--o{ CART_ITEM : has
    BOOK ||--o{ CART_ITEM : "is in"
    ORDERS ||--o{ ORDER_ITEM : has
    BOOK ||--o{ ORDER_ITEM : "is in"
    ORDERS ||--|| PAYMENT : "paid by"

    BOOK { long id string title string author string isbn decimal price int stock string coverUrl }
    CATEGORY { long id string name }
    BRAND { long id string name }
    CART { string id datetime createdAt }
    CART_ITEM { long id int quantity }
    ORDERS { long id string orderNumber decimal total string status string shipName string shipAddress datetime createdAt }
    ORDER_ITEM { long id string title decimal unitPrice int quantity }
    PAYMENT { long id string method string status string transactionId decimal amount }
```

Order items copy the title and unit price at purchase time, so later price changes do not alter past orders.

### REST endpoints

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/books?category=&brand=&q=` | Browse and search |
| GET | `/api/books/{id}` | Book details |
| GET | `/api/categories` | Category list |
| GET | `/api/brands` | Brand list |
| GET | `/api/cart/{cartId}` | View cart |
| POST | `/api/cart/{cartId}/items` | Add a book |
| PUT | `/api/cart/{cartId}/items/{itemId}` | Change quantity |
| DELETE | `/api/cart/{cartId}/items/{itemId}` | Remove a line |
| POST | `/api/orders/checkout` | Validate cart and address, take payment, create the order |
| GET | `/api/orders/{id}` | Order confirmation details |

### Checkout flow

```mermaid
sequenceDiagram
    participant UI as Frontend
    participant OC as OrderController
    participant OS as OrderService
    participant PS as PaymentService
    participant DB as Database

    UI->>OC: POST /api/orders/checkout (cartId, address, payment method)
    OC->>OS: checkout(request)
    OS->>DB: load cart and check stock
    OS->>PS: charge(total, method)
    PS-->>OS: approved / declined
    alt approved
        OS->>DB: save order, items, payment; reduce stock; clear cart
        OS-->>UI: 201 order confirmation
    else declined
        OS-->>UI: 402 payment failed, cart kept
    end
```

Checkout runs in one database transaction, so stock, order and payment are saved together or not at all.

### Error handling
| Case | Response |
|------|----------|
| Book or order not found | 404 |
| Invalid quantity, empty cart or missing address | 400 |
| Insufficient stock | 409 |
| Payment declined | 402 |

---

## 4. Assumptions

1. **No accounts.** With authentication out of scope, the cart is tied to an anonymous `cartId` created by the frontend, and any visitor can check out as a guest.
2. **Wireframe items left out.** These appear in the wireframes but are excluded by the brief: login, member/guest sign-in, recommended/related books, order history with Buy It Again, gift points redemption, shipment tracking and shipping-rate calculation.
3. **Payment is simulated.** There is no real gateway. The mock approves unless a test rule declines it. Only credit and debit card are supported. Card numbers are not stored.
4. **Currency is rupees (₹),** as shown in the wireframes. Prices are stored as decimals.
5. **No tax or shipping fee.** The total is the sum of the line totals.
6. **One country, one address per order.** The address is stored on the order, not as a reusable address book.
7. **Reviews and ratings** shown on the details wireframe are not part of this scope.
8. **Stock is a simple count.** It is reduced on a confirmed order and not reserved while items sit in a cart.
9. **Database:** H2 in-memory for development and PostgreSQL for deployment, using the same schema.
10. **The wireframes are low resolution,** so field names on the checkout form are inferred from standard address and card fields.
