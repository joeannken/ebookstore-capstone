# E-Bookstore: Simple Database Design

Based on the wireframes and [`Architecture.md`](Architecture.md). The model has five entities: **Product, Cart, CartItem, Order, Payment**. It has no user, authentication, role, permission or audit tables.

---

## 1. Entity Relationship Diagram

```mermaid
erDiagram
    PRODUCT ||--o{ CART_ITEM : "appears in"
    CART ||--o{ CART_ITEM : contains
    CART ||--o| ORDERS : "becomes"
    ORDERS ||--|| PAYMENT : "is paid by"

    PRODUCT {
        bigint product_id PK
        varchar title
        varchar author
        varchar isbn
        text description
        varchar category
        varchar brand
        decimal price
        int stock_quantity
        varchar cover_image_url
    }
    CART {
        bigint cart_id PK
        varchar status
        timestamp created_at
    }
    CART_ITEM {
        bigint cart_item_id PK
        bigint cart_id FK
        bigint product_id FK
        int quantity
        decimal unit_price
    }
    ORDERS {
        bigint order_id PK
        bigint cart_id FK
        varchar order_number
        decimal total_amount
        varchar status
        varchar recipient_name
        varchar street_address
        varchar city
        varchar state
        varchar postal_code
        varchar phone
        timestamp order_date
    }
    PAYMENT {
        bigint payment_id PK
        bigint order_id FK
        varchar payment_method
        decimal amount
        varchar status
        varchar transaction_id
        timestamp payment_date
    }
```

---

## 2. Entities

### 2.1 Product
A book that can be browsed and bought. Category and brand are plain columns so the catalogue can be filtered without extra tables.

| Field Name | Data Type | Description |
|------------|-----------|-------------|
| `product_id` | BIGINT | **Primary key.** Auto-generated unique ID. |
| `title` | VARCHAR(255) | Book title. Required. |
| `author` | VARCHAR(150) | Author name. Required. |
| `isbn` | VARCHAR(20) | ISBN. Unique. |
| `description` | TEXT | Short description shown on the details page. |
| `category` | VARCHAR(100) | Category used for the category filter, e.g. "Technology". |
| `brand` | VARCHAR(100) | Publisher/brand used for the brand filter, e.g. "O'Reilly". |
| `price` | DECIMAL(10,2) | Current selling price. Must be 0 or more. |
| `stock_quantity` | INT | Copies available. Default 0. Must be 0 or more. |
| `cover_image_url` | VARCHAR(500) | Link to the cover image. |

### 2.2 Cart
A shopping basket. With no user table, a cart is identified only by its own ID, which the frontend keeps.

| Field Name | Data Type | Description |
|------------|-----------|-------------|
| `cart_id` | BIGINT | **Primary key.** Auto-generated unique ID. |
| `status` | VARCHAR(20) | `ACTIVE` while shopping, `CHECKED_OUT` after an order is placed. Default `ACTIVE`. |
| `created_at` | TIMESTAMP | When the cart was created. Default current time. |

### 2.3 CartItem
One book line inside a cart.

| Field Name | Data Type | Description |
|------------|-----------|-------------|
| `cart_item_id` | BIGINT | **Primary key.** Auto-generated unique ID. |
| `cart_id` | BIGINT | **Foreign key** to `Cart.cart_id`. Required. |
| `product_id` | BIGINT | **Foreign key** to `Product.product_id`. Required. |
| `quantity` | INT | Number of copies. Must be at least 1. |
| `unit_price` | DECIMAL(10,2) | Product price copied when the book was added, so later price changes do not alter this cart or its order. |

Line total = `quantity × unit_price`. It is calculated and not stored.

### 2.4 Order
A confirmed purchase. An order is created from one cart, and that cart's items are the order's items. The delivery address is stored on the order. The table is named `orders` because `ORDER` is a reserved SQL word.

| Field Name | Data Type | Description |
|------------|-----------|-------------|
| `order_id` | BIGINT | **Primary key.** Auto-generated unique ID. |
| `cart_id` | BIGINT | **Foreign key** to `Cart.cart_id`. Unique, so one cart makes at most one order. |
| `order_number` | VARCHAR(30) | Readable number shown on the confirmation screen, e.g. `ORD-2026-00001`. Unique. |
| `total_amount` | DECIMAL(10,2) | Sum of the cart's line totals at checkout. |
| `status` | VARCHAR(20) | `PENDING`, `CONFIRMED` or `FAILED`. Default `PENDING`. |
| `recipient_name` | VARCHAR(100) | Name for delivery. |
| `street_address` | VARCHAR(255) | Street address for delivery. |
| `city` | VARCHAR(100) | Delivery city. |
| `state` | VARCHAR(100) | Delivery state. |
| `postal_code` | VARCHAR(20) | Delivery postal code. |
| `phone` | VARCHAR(20) | Contact phone number. |
| `order_date` | TIMESTAMP | When the order was placed. Default current time. |

### 2.5 Payment
The payment attempt for an order.

| Field Name | Data Type | Description |
|------------|-----------|-------------|
| `payment_id` | BIGINT | **Primary key.** Auto-generated unique ID. |
| `order_id` | BIGINT | **Foreign key** to `Order.order_id`. Unique, so one order has one payment. |
| `payment_method` | VARCHAR(20) | `CREDIT_CARD` or `DEBIT_CARD`. |
| `amount` | DECIMAL(10,2) | Amount charged. Equals `Order.total_amount`. |
| `status` | VARCHAR(20) | `SUCCESS` or `FAILED`. |
| `transaction_id` | VARCHAR(50) | Reference returned by the (mock) payment gateway. |
| `payment_date` | TIMESTAMP | When the payment was processed. Default current time. |

Card numbers are never stored.

---

## 3. Keys

### Primary keys
| Entity | Primary key |
|--------|-------------|
| Product | `product_id` |
| Cart | `cart_id` |
| CartItem | `cart_item_id` |
| Order | `order_id` |
| Payment | `payment_id` |

### Foreign keys
| Child table | Column | References | On delete |
|-------------|--------|------------|-----------|
| CartItem | `cart_id` | Cart(`cart_id`) | CASCADE: deleting a cart removes its items |
| CartItem | `product_id` | Product(`product_id`) | RESTRICT: a product used in a cart cannot be deleted |
| Order | `cart_id` | Cart(`cart_id`) | RESTRICT |
| Payment | `order_id` | Order(`order_id`) | RESTRICT |

### Other constraints
| Table | Constraint |
|-------|------------|
| Product | `isbn` UNIQUE; `price >= 0`; `stock_quantity >= 0` |
| CartItem | `quantity >= 1`; UNIQUE (`cart_id`, `product_id`) so a book appears once per cart and adding it again raises the quantity |
| Order | `cart_id` UNIQUE; `order_number` UNIQUE |
| Payment | `order_id` UNIQUE |

---

## 4. Relationships

| Relationship | Type | Meaning |
|--------------|------|---------|
| Cart to CartItem | One to many | A cart holds many items; each item belongs to one cart. |
| Product to CartItem | One to many | A book can be in many carts; each item refers to one book. |
| Cart to Order | One to zero-or-one | A cart becomes at most one order; each order comes from exactly one cart. |
| Order to Payment | One to one | Each order has one payment; each payment belongs to one order. |

Cart and Product have a many-to-many relationship, resolved through CartItem.

---

## 5. SQL (H2 and PostgreSQL compatible)

```sql
CREATE TABLE product (
    product_id      BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    title           VARCHAR(255)  NOT NULL,
    author          VARCHAR(150)  NOT NULL,
    isbn            VARCHAR(20)   UNIQUE,
    description     TEXT,
    category        VARCHAR(100),
    brand           VARCHAR(100),
    price           DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock_quantity  INT           NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    cover_image_url VARCHAR(500)
);

CREATE TABLE cart (
    cart_id    BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    status     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE cart_item (
    cart_item_id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    cart_id      BIGINT        NOT NULL REFERENCES cart(cart_id) ON DELETE CASCADE,
    product_id   BIGINT        NOT NULL REFERENCES product(product_id),
    quantity     INT           NOT NULL CHECK (quantity >= 1),
    unit_price   DECIMAL(10,2) NOT NULL,
    UNIQUE (cart_id, product_id)
);

CREATE TABLE orders (
    order_id       BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    cart_id        BIGINT        NOT NULL UNIQUE REFERENCES cart(cart_id),
    order_number   VARCHAR(30)   NOT NULL UNIQUE,
    total_amount   DECIMAL(10,2) NOT NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    recipient_name VARCHAR(100)  NOT NULL,
    street_address VARCHAR(255)  NOT NULL,
    city           VARCHAR(100)  NOT NULL,
    state          VARCHAR(100)  NOT NULL,
    postal_code    VARCHAR(20)   NOT NULL,
    phone          VARCHAR(20),
    order_date     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment (
    payment_id     BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    order_id       BIGINT        NOT NULL UNIQUE REFERENCES orders(order_id),
    payment_method VARCHAR(20)   NOT NULL,
    amount         DECIMAL(10,2) NOT NULL,
    status         VARCHAR(20)   NOT NULL,
    transaction_id VARCHAR(50),
    payment_date   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 6. Design Notes

- **Five tables only.** There is no separate OrderItem table. An order reuses the items of the cart it came from. The cart is marked `CHECKED_OUT` after payment, and its items must not be changed after that.
- **Category and brand** are text columns on Product, not separate tables. This keeps the model small but allows spelling variations. A later version could move them into their own tables.
- **Differences from `Architecture.md`.** That file sketched separate Category, Brand and OrderItem tables. This model follows the five-entity brief, so those three are merged into Product and the Cart/CartItem pair.
- **No customer data.** There is no user table, so orders cannot be tied to an account. The cart ID and the order number are how a visitor finds their order.
- **Stock** is reduced when an order is confirmed, not when an item is added to a cart.
