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
