# E-Bookstore: Sample Spring Boot Backend

A small Spring Boot backend that implements [`ApiDesign.md`](ApiDesign.md), using the tables from [`DatabaseDesign.md`](DatabaseDesign.md) and the layers from [`Architecture.md`](Architecture.md).

**Tested.** All code below was compiled with Java 17 and Spring Boot 3.2.0 and run against the H2 in-memory database. I called every endpoint, including the error cases (404, 400, 409, 402), and the whole journey worked: browse, add to cart, checkout, a declined payment, a retry that succeeded, and the confirmation. Stock went from 10 to 8 after buying 2 copies.

**Checked against the design documents.** The code in this file is built into a runnable project, [`simple-bookstore/`](simple-bookstore/), by [`extract-from-samplecode.ps1`](simple-bookstore/extract-from-samplecode.ps1), and 81 checks compare the running app with [`DatabaseDesign.md`](DatabaseDesign.md) and [`ApiDesign.md`](ApiDesign.md). The first run found 5 defects, which are fixed in this file: CHECK constraints, column defaults, `ON DELETE CASCADE`, the `TEXT` description column, and `@NotNull` on payment fields. See [`docs/DESIGN_TRACEABILITY.md`](docs/DESIGN_TRACEABILITY.md).

**Not included:** authentication, authorization, JWT, security configuration, Docker, Kubernetes, messaging, microservices, cloud deployment.

---

## 1. Package structure

```
bookstore/
├── pom.xml
└── src/main/
    ├── java/com/bookstore/
    │   ├── BookstoreApplication.java
    │   ├── controller/
    │   │   ├── ProductController.java
    │   │   ├── CartController.java
    │   │   └── OrderController.java        (checkout, payment, confirmation)
    │   ├── service/
    │   │   ├── ProductService.java
    │   │   ├── CartService.java
    │   │   ├── OrderService.java
    │   │   └── PaymentService.java         (mock gateway)
    │   ├── repository/
    │   │   ├── ProductRepository.java
    │   │   ├── CartRepository.java
    │   │   ├── CartItemRepository.java
    │   │   ├── OrderRepository.java
    │   │   └── PaymentRepository.java
    │   ├── entity/
    │   │   ├── Product.java
    │   │   ├── Cart.java
    │   │   ├── CartItem.java
    │   │   ├── Order.java
    │   │   └── Payment.java
    │   ├── dto/
    │   │   ├── CartDtos.java
    │   │   └── OrderDtos.java
    │   └── exception/
    │       ├── NotFoundException.java
    │       ├── BadRequestException.java
    │       ├── ConflictException.java
    │       ├── PaymentDeclinedException.java
    │       └── GlobalExceptionHandler.java
    └── resources/
        ├── application.properties
        └── data.sql                         (sample books)
```

| Layer | Class names | Job |
|-------|-------------|-----|
| Controller | `ProductController`, `CartController`, `OrderController` | Receive HTTP requests, return JSON. No business logic. |
| Service | `ProductService`, `CartService`, `OrderService`, `PaymentService` | Business rules: stock checks, totals, order creation, payment. |
| Repository | `ProductRepository`, `CartRepository`, `CartItemRepository`, `OrderRepository`, `PaymentRepository` | Database access through Spring Data JPA. |
| Entity | `Product`, `Cart`, `CartItem`, `Order`, `Payment` | One class per table. |
| DTO | `CartDtos`, `OrderDtos` | Request and response shapes from `ApiDesign.md`. |

---

## 2. Build file: `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <groupId>com.bookstore</groupId>
    <artifactId>bookstore</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

## 3. Configuration

**`BookstoreApplication.java`**
```java
package com.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookstoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
```

**`application.properties`**
```properties
spring.application.name=bookstore

# In-memory H2 database, created at startup and loaded from data.sql
spring.datasource.url=jdbc:h2:mem:bookstoredb
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.defer-datasource-initialization=true
spring.jpa.open-in-view=false

spring.h2.console.enabled=true
```

**`data.sql`** (sample books)
```sql
INSERT INTO product (title, author, isbn, description, category, brand, price, stock_quantity, cover_image_url) VALUES
('The Joy of Minimalism', 'Daniel Reed', '978-0000000001', 'Simplify your life, one choice at a time.', 'Self Help', 'Orbit Books', 149.00, 10, 'https://example.com/covers/joy-of-minimalism.jpg'),
('The Path to Success', 'Leo Wright', '978-0000000002', 'Habits and mindset of high achievers.', 'Self Help', 'Orbit Books', 199.00, 8, 'https://example.com/covers/path-to-success.jpg'),
('The Art of Focus', 'Rajan Patel', '978-0000000003', 'Deep work in a distracted world.', 'Business', 'Nova Press', 249.00, 5, 'https://example.com/covers/art-of-focus.jpg'),
('The Art of Learning', 'Maya Iyer', '978-0000000004', 'How to learn anything faster.', 'Education', 'Nova Press', 179.00, 1, 'https://example.com/covers/art-of-learning.jpg'),
('Midnight Library Nights', 'Sara Khan', '978-0000000005', 'A quiet mystery set in a city library.', 'Fiction', 'Lantern House', 99.00, 12, 'https://example.com/covers/midnight-library.jpg');
```

---

## 4. Entity classes

**`Product.java`**
```java
package com.bookstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 150)
    private String author;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String brand;

    @Check(constraints = "price >= 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Check(constraints = "stock_quantity >= 0")
    @ColumnDefault("0")
    @Column(nullable = false)
    private int stockQuantity;

    @Column(length = 500)
    private String coverImageUrl;
}
```

**`Cart.java`**
```java
package com.bookstore.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cart")
@Getter
@Setter
@NoArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;

    /** ACTIVE while shopping, CHECKED_OUT after payment succeeds. */
    @ColumnDefault("'ACTIVE'")
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @JsonIgnore
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();
}
```

**`CartItem.java`**
```java
package com.bookstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_item",
       uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "product_id"}))
@Getter
@Setter
@NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartItemId;

    /** Deleting a cart deletes its items (ON DELETE CASCADE). */
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ManyToOne(optional = false)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Check(constraints = "quantity >= 1")
    @Column(nullable = false)
    private int quantity;

    /** Price copied from the product when the book was added. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /** Calculated, not stored. */
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
```

**`Order.java`**
```java
package com.bookstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Table is named "orders" because ORDER is a reserved SQL word. */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    /** One cart becomes at most one order. */
    @OneToOne(optional = false)
    @JoinColumn(name = "cart_id", unique = true)
    private Cart cart;

    @Column(nullable = false, unique = true, length = 30)
    private String orderNumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /** PENDING until payment succeeds, then CONFIRMED. */
    @ColumnDefault("'PENDING'")
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(nullable = false, length = 100)
    private String recipientName;

    @Column(nullable = false)
    private String streetAddress;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 20)
    private String postalCode;

    @Column(length = 20)
    private String phone;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();
}
```

**`Payment.java`**
```java
package com.bookstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    /** One order has one payment. */
    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    /** CREDIT_CARD or DEBIT_CARD. Card numbers are never stored. */
    @Column(nullable = false, length = 20)
    private String paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 50)
    private String transactionId;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(nullable = false)
    private LocalDateTime paymentDate = LocalDateTime.now();
}
```

---

## 5. Repository interfaces

**`ProductRepository.java`**
```java
package com.bookstore.repository;

import com.bookstore.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where (:category is null or p.category = :category)
              and (:brand is null or p.brand = :brand)
              and (:q is null
                   or lower(p.title)  like lower(concat('%', :q, '%'))
                   or lower(p.author) like lower(concat('%', :q, '%')))
            order by p.title
            """)
    List<Product> search(@Param("category") String category,
                         @Param("brand") String brand,
                         @Param("q") String q);

    @Query("select distinct p.category from Product p where p.category is not null order by p.category")
    List<String> findCategories();

    @Query("select distinct p.brand from Product p where p.brand is not null order by p.brand")
    List<String> findBrands();
}
```

**`CartRepository.java`**
```java
package com.bookstore.repository;

import com.bookstore.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}
```

**`CartItemRepository.java`**
```java
package com.bookstore.repository;

import com.bookstore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
```

**`OrderRepository.java`**
```java
package com.bookstore.repository;

import com.bookstore.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Used to stop a second order being created for the same cart. */
    boolean existsByCartCartId(Long cartId);
}
```

**`PaymentRepository.java`**
```java
package com.bookstore.repository;

import com.bookstore.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderOrderId(Long orderId);
}
```

---

## 6. DTOs (request and response shapes)

**`CartDtos.java`**
```java
package com.bookstore.dto;

import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class CartDtos {

    public record AddItemRequest(
            @NotNull(message = "productId is required") Long productId,
            @Min(value = 1, message = "quantity must be at least 1") int quantity) {
    }

    public record UpdateItemRequest(
            @Min(value = 1, message = "quantity must be at least 1") int quantity) {
    }

    public record CartItemResponse(Long cartItemId, Long productId, String title, String coverImageUrl,
                                   int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

        public static CartItemResponse from(CartItem i) {
            return new CartItemResponse(i.getCartItemId(), i.getProduct().getProductId(),
                    i.getProduct().getTitle(), i.getProduct().getCoverImageUrl(),
                    i.getQuantity(), i.getUnitPrice(), i.lineTotal());
        }
    }

    public record CartResponse(Long cartId, String status, List<CartItemResponse> items, BigDecimal totalAmount) {

        public static CartResponse from(Cart cart) {
            List<CartItemResponse> items = cart.getItems().stream().map(CartItemResponse::from).toList();
            BigDecimal total = items.stream().map(CartItemResponse::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new CartResponse(cart.getCartId(), cart.getStatus(), items, total);
        }
    }
}
```

**`OrderDtos.java`**
```java
package com.bookstore.dto;

import com.bookstore.entity.Order;
import com.bookstore.entity.Payment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    public record AddressDto(
            @NotBlank(message = "recipientName is required") String recipientName,
            @NotBlank(message = "streetAddress is required") String streetAddress,
            @NotBlank(message = "city is required") String city,
            @NotBlank(message = "state is required") String state,
            @NotBlank(message = "postalCode is required") String postalCode,
            String phone) {
    }

    public record CheckoutRequest(
            @NotNull(message = "cartId is required") Long cartId,
            @NotNull(message = "shippingAddress is required") @Valid AddressDto shippingAddress) {
    }

    public record PaymentRequest(
            @NotNull(message = "paymentMethod is required")
            @Pattern(regexp = "CREDIT_CARD|DEBIT_CARD", message = "paymentMethod must be CREDIT_CARD or DEBIT_CARD")
            String paymentMethod,
            @NotBlank(message = "cardHolderName is required") String cardHolderName,
            @NotNull(message = "cardNumber is required")
            @Pattern(regexp = "\\d{12,19}", message = "cardNumber must be 12 to 19 digits") String cardNumber,
            @NotBlank(message = "expiry is required") String expiry,
            @NotNull(message = "cvv is required")
            @Pattern(regexp = "\\d{3,4}", message = "cvv must be 3 or 4 digits") String cvv) {
    }

    public record PaymentResponse(Long paymentId, String paymentMethod, BigDecimal amount, String status,
                                  String transactionId, LocalDateTime paymentDate) {

        public static PaymentResponse from(Payment p) {
            return new PaymentResponse(p.getPaymentId(), p.getPaymentMethod(), p.getAmount(),
                    p.getStatus(), p.getTransactionId(), p.getPaymentDate());
        }
    }

    public record OrderResponse(Long orderId, String orderNumber, Long cartId, String status,
                                BigDecimal totalAmount, AddressDto shippingAddress,
                                List<CartDtos.CartItemResponse> items, PaymentResponse payment,
                                LocalDateTime orderDate) {

        public static OrderResponse from(Order o, Payment payment) {
            AddressDto address = new AddressDto(o.getRecipientName(), o.getStreetAddress(), o.getCity(),
                    o.getState(), o.getPostalCode(), o.getPhone());
            List<CartDtos.CartItemResponse> items = o.getCart().getItems().stream()
                    .map(CartDtos.CartItemResponse::from).toList();
            return new OrderResponse(o.getOrderId(), o.getOrderNumber(), o.getCart().getCartId(), o.getStatus(),
                    o.getTotalAmount(), address, items,
                    payment == null ? null : PaymentResponse.from(payment), o.getOrderDate());
        }
    }

    public record FiltersResponse(List<String> categories, List<String> brands) {
    }
}
```

---

## 7. Service classes

**`ProductService.java`** (product catalog)
```java
package com.bookstore.service;

import com.bookstore.dto.OrderDtos.FiltersResponse;
import com.bookstore.entity.Product;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> search(String category, String brand, String q) {
        return productRepository.search(blankToNull(category), blankToNull(brand), blankToNull(q));
    }

    public Product getById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    public FiltersResponse getFilters() {
        return new FiltersResponse(productRepository.findCategories(), productRepository.findBrands());
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
```

**`CartService.java`** (shopping cart)
```java
package com.bookstore.service;

import com.bookstore.dto.CartDtos.AddItemRequest;
import com.bookstore.dto.CartDtos.CartResponse;
import com.bookstore.dto.CartDtos.UpdateItemRequest;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Product;
import com.bookstore.exception.ConflictException;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartResponse createCart() {
        return CartResponse.from(cartRepository.save(new Cart()));
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long cartId) {
        return CartResponse.from(findCart(cartId));
    }

    public CartResponse addItem(Long cartId, AddItemRequest req) {
        Cart cart = findActiveCart(cartId);
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + req.productId()));

        // If the book is already in the cart, raise its quantity instead of adding a second line.
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getProductId().equals(product.getProductId()))
                .findFirst()
                .orElse(null);

        int newQuantity = (item == null ? 0 : item.getQuantity()) + req.quantity();
        checkStock(product, newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setUnitPrice(product.getPrice());
            cart.getItems().add(item);
        }
        item.setQuantity(newQuantity);

        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse updateItem(Long cartId, Long cartItemId, UpdateItemRequest req) {
        Cart cart = findActiveCart(cartId);
        CartItem item = findItem(cart, cartItemId);
        checkStock(item.getProduct(), req.quantity());
        item.setQuantity(req.quantity());
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse removeItem(Long cartId, Long cartItemId) {
        Cart cart = findActiveCart(cartId);
        CartItem item = findItem(cart, cartItemId);
        cart.getItems().remove(item); // orphanRemoval deletes the row
        return CartResponse.from(cartRepository.save(cart));
    }

    // ---- helpers ----

    private Cart findCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new NotFoundException("Cart not found: " + cartId));
    }

    private Cart findActiveCart(Long cartId) {
        Cart cart = findCart(cartId);
        if (!"ACTIVE".equals(cart.getStatus())) {
            throw new ConflictException("Cart " + cartId + " is already checked out");
        }
        return cart;
    }

    private CartItem findItem(Cart cart, Long cartItemId) {
        return cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item not found: " + cartItemId));
    }

    private void checkStock(Product product, int wanted) {
        if (wanted > product.getStockQuantity()) {
            throw new ConflictException("Not enough stock for '" + product.getTitle()
                    + "'. Available: " + product.getStockQuantity());
        }
    }
}
```

**`OrderService.java`** (checkout, payment, order confirmation)
```java
package com.bookstore.service;

import com.bookstore.dto.OrderDtos.AddressDto;
import com.bookstore.dto.OrderDtos.CheckoutRequest;
import com.bookstore.dto.OrderDtos.OrderResponse;
import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Order;
import com.bookstore.entity.Payment;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ConflictException;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.PaymentRepository;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

@Service
@Transactional
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final PaymentService paymentService;

    public OrderService(CartRepository cartRepository, OrderRepository orderRepository,
                        PaymentRepository paymentRepository, ProductRepository productRepository,
                        PaymentService paymentService) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.paymentService = paymentService;
    }

    /** Checkout: validate the cart, stock and address, then create a PENDING order. */
    public OrderResponse checkout(CheckoutRequest req) {
        Cart cart = cartRepository.findById(req.cartId())
                .orElseThrow(() -> new NotFoundException("Cart not found: " + req.cartId()));

        if (!"ACTIVE".equals(cart.getStatus()) || orderRepository.existsByCartCartId(cart.getCartId())) {
            throw new ConflictException("An order already exists for cart " + cart.getCartId());
        }
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }
        verifyStock(cart);

        AddressDto a = req.shippingAddress();
        Order order = new Order();
        order.setCart(cart);
        order.setTotalAmount(total(cart));
        order.setRecipientName(a.recipientName());
        order.setStreetAddress(a.streetAddress());
        order.setCity(a.city());
        order.setState(a.state());
        order.setPostalCode(a.postalCode());
        order.setPhone(a.phone());
        order.setOrderNumber("TEMP-" + System.nanoTime()); // replaced below once the ID is known
        order = orderRepository.save(order);
        order.setOrderNumber(String.format("ORD-%d-%05d", Year.now().getValue(), order.getOrderId()));

        return OrderResponse.from(order, null);
    }

    /** Payment: charge the order. On success confirm it, reduce stock and close the cart. */
    public OrderResponse pay(Long orderId, PaymentRequest req) {
        Order order = findOrder(orderId);

        if (paymentRepository.findByOrderOrderId(orderId).isPresent()) {
            throw new ConflictException("Order " + orderId + " is already paid");
        }
        verifyStock(order.getCart());

        // Throws PaymentDeclinedException (HTTP 402) and saves nothing if declined.
        String transactionId = paymentService.charge(order.getTotalAmount(), req);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(req.paymentMethod());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("SUCCESS");
        payment.setTransactionId(transactionId);
        payment = paymentRepository.save(payment);

        for (CartItem item : order.getCart().getItems()) {
            var product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }
        order.getCart().setStatus("CHECKED_OUT");
        order.setStatus("CONFIRMED");

        return OrderResponse.from(order, payment);
    }

    /** Order confirmation: read an order back. */
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = findOrder(orderId);
        Payment payment = paymentRepository.findByOrderOrderId(orderId).orElse(null);
        return OrderResponse.from(order, payment);
    }

    // ---- helpers ----

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    private BigDecimal total(Cart cart) {
        return cart.getItems().stream().map(CartItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void verifyStock(Cart cart) {
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                throw new ConflictException("Not enough stock for '" + item.getProduct().getTitle()
                        + "'. Available: " + item.getProduct().getStockQuantity());
            }
        }
    }
}
```

**`PaymentService.java`** (mock payment gateway)
```java
package com.bookstore.service;

import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.exception.PaymentDeclinedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Mock payment gateway. No real money moves and card details are never stored.
 * Test rule: a card number ending in 0000 is declined; every other card is approved.
 */
@Service
public class PaymentService {

    /** Returns a transaction ID when approved, or throws PaymentDeclinedException. */
    public String charge(BigDecimal amount, PaymentRequest req) {
        if (req.cardNumber().endsWith("0000")) {
            throw new PaymentDeclinedException("Payment declined");
        }
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
```

---

## 8. Controller classes

**`ProductController.java`**
```java
package com.bookstore.controller;

import com.bookstore.dto.OrderDtos.FiltersResponse;
import com.bookstore.entity.Product;
import com.bookstore.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products?category=&brand=&q= */
    @GetMapping
    public List<Product> list(@RequestParam(required = false) String category,
                              @RequestParam(required = false) String brand,
                              @RequestParam(required = false) String q) {
        return productService.search(category, brand, q);
    }

    /** GET /api/products/filters (declared before /{productId} so "filters" is not read as an ID) */
    @GetMapping("/filters")
    public FiltersResponse filters() {
        return productService.getFilters();
    }

    /** GET /api/products/{productId} */
    @GetMapping("/{productId}")
    public Product get(@PathVariable Long productId) {
        return productService.getById(productId);
    }
}
```

**`CartController.java`**
```java
package com.bookstore.controller;

import com.bookstore.dto.CartDtos.AddItemRequest;
import com.bookstore.dto.CartDtos.CartResponse;
import com.bookstore.dto.CartDtos.UpdateItemRequest;
import com.bookstore.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@CrossOrigin
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** POST /api/carts */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse create() {
        return cartService.createCart();
    }

    /** GET /api/carts/{cartId} */
    @GetMapping("/{cartId}")
    public CartResponse get(@PathVariable Long cartId) {
        return cartService.getCart(cartId);
    }

    /** POST /api/carts/{cartId}/items */
    @PostMapping("/{cartId}/items")
    public CartResponse addItem(@PathVariable Long cartId, @Valid @RequestBody AddItemRequest req) {
        return cartService.addItem(cartId, req);
    }

    /** PUT /api/carts/{cartId}/items/{cartItemId} */
    @PutMapping("/{cartId}/items/{cartItemId}")
    public CartResponse updateItem(@PathVariable Long cartId, @PathVariable Long cartItemId,
                                   @Valid @RequestBody UpdateItemRequest req) {
        return cartService.updateItem(cartId, cartItemId, req);
    }

    /** DELETE /api/carts/{cartId}/items/{cartItemId} */
    @DeleteMapping("/{cartId}/items/{cartItemId}")
    public CartResponse removeItem(@PathVariable Long cartId, @PathVariable Long cartItemId) {
        return cartService.removeItem(cartId, cartItemId);
    }
}
```

**`OrderController.java`** (checkout, payment, order confirmation)
```java
package com.bookstore.controller;

import com.bookstore.dto.OrderDtos.CheckoutRequest;
import com.bookstore.dto.OrderDtos.OrderResponse;
import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST /api/orders : checkout, creates a PENDING order. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@Valid @RequestBody CheckoutRequest req) {
        return orderService.checkout(req);
    }

    /** POST /api/orders/{orderId}/payment : pay, confirms the order. */
    @PostMapping("/{orderId}/payment")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse pay(@PathVariable Long orderId, @Valid @RequestBody PaymentRequest req) {
        return orderService.pay(orderId, req);
    }

    /** GET /api/orders/{orderId} : order confirmation. */
    @GetMapping("/{orderId}")
    public OrderResponse get(@PathVariable Long orderId) {
        return orderService.getOrder(orderId);
    }
}
```

---

## 9. Error handling

**`NotFoundException.java`**, **`BadRequestException.java`**, **`ConflictException.java`** and **`PaymentDeclinedException.java`** all look the same. Only the class name changes.
```java
package com.bookstore.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

**`GlobalExceptionHandler.java`** turns each exception into the `{ "status", "message" }` body from `ApiDesign.md`.
```java
package com.bookstore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(int status, String message) {
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(NotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> badRequest(BadRequestException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> conflict(ConflictException e) {
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ErrorResponse> declined(PaymentDeclinedException e) {
        return build(HttpStatus.PAYMENT_REQUIRED, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message));
    }
}
```

---

## 10. Run and try it

```powershell
mvn spring-boot:run
```

The server starts on http://localhost:8080. Check the database at http://localhost:8080/h2-console with JDBC URL `jdbc:h2:mem:bookstoredb`, user `sa` and an empty password.

```powershell
$b = 'http://localhost:8080'; $j = 'application/json'

# 1. Browse
Invoke-RestMethod "$b/api/products?category=Self%20Help"

# 2. Create a cart and add a book
$cart = Invoke-RestMethod "$b/api/carts" -Method Post
Invoke-RestMethod "$b/api/carts/$($cart.cartId)/items" -Method Post -ContentType $j -Body '{"productId":1,"quantity":2}'

# 3. Checkout
$addr = '{"recipientName":"Asha Rao","streetAddress":"12 MG Road","city":"Bengaluru","state":"Karnataka","postalCode":"560001","phone":"9876543210"}'
$order = Invoke-RestMethod "$b/api/orders" -Method Post -ContentType $j -Body ('{"cartId":' + $cart.cartId + ',"shippingAddress":' + $addr + '}')

# 4. Pay (a card ending in 0000 is declined, any other is approved)
$pay = '{"paymentMethod":"CREDIT_CARD","cardHolderName":"Asha Rao","cardNumber":"4111111111111111","expiry":"12/28","cvv":"123"}'
Invoke-RestMethod "$b/api/orders/$($order.orderId)/payment" -Method Post -ContentType $j -Body $pay

# 5. Confirmation
Invoke-RestMethod "$b/api/orders/$($order.orderId)"
```

### Results from my test run

| Step | Call | Result |
|------|------|--------|
| Browse | `GET /api/products` | 200, 5 books |
| Filter | `?category=Self Help`, `?brand=Nova Press`, `?q=focus` | 2, 2 and 1 books |
| Details | `GET /api/products/999` | 404 `Product not found: 999` |
| Add to cart | 2 copies of book 1 | total 298.00 |
| Add again | 1 more copy of book 1 | one line, quantity 3, total 447.00 |
| Too many | 2 copies of a book with stock 1 | 409 `Not enough stock...` |
| Bad quantity | quantity 0 | 400 `quantity must be at least 1` |
| Update, remove | PUT, DELETE on items | totals recalculated |
| Checkout, empty cart | `POST /api/orders` | 400 `Cart is empty` |
| Checkout, missing address fields | `POST /api/orders` | 400 listing the missing fields |
| Checkout | valid cart | 201, `ORD-2026-00001`, `PENDING` |
| Checkout again | same cart | 409 `An order already exists...` |
| Pay, wrong method | `UPI` | 400 |
| Pay, declined card | ends in `0000` | 402 `Payment declined`, order stays `PENDING` |
| Pay, retry | other card | 201, order `CONFIRMED`, payment `SUCCESS` |
| Pay twice | second payment | 409 `already paid` |
| Confirmation | `GET /api/orders/1` | 200 with items, address and payment |
| After payment | cart status, product stock | `CHECKED_OUT`, stock 10 down to 8 |

---

## 11. Notes

1. **Everything runs in transactions.** `OrderService.pay` saves the payment, reduces stock and confirms the order together. If the payment is declined, nothing is saved.
2. **The mock gateway** declines any card ending in `0000` so you can test a failure. Replace `PaymentService.charge` with a real gateway call later.
3. **Card details are never stored.** They are read from the request, used by the mock and thrown away.
4. **The order number** is built from the database ID (`ORD-2026-00001`), so it is unique without a separate counter.
5. **Entities are not returned directly, except `Product`.** Carts and orders go out as DTOs so the JSON matches `ApiDesign.md` and avoids loops between `Cart` and `CartItem`.
6. **No customer data.** There is no user table, so a cart or order is found only by its ID.
7. **This is not the code in `backend/`.** The `backend/` folder holds the first, larger version with login and gift points. This file is the simplified version.
8. **No unit tests are included.** Behaviour is checked by calling the running server. The checks are in [`simple-bookstore/traceability-tests.ps1`](simple-bookstore/traceability-tests.ps1) (81 checks, all passing). Add `@SpringBootTest` tests if your course needs them.
9. **The database comes from the entities.** The tables are created from the Java annotations (`ddl-auto=create-drop`), not from the SQL in `DatabaseDesign.md`. The annotations `@Check`, `@ColumnDefault` and `@OnDelete` are there so the live tables match that SQL.
