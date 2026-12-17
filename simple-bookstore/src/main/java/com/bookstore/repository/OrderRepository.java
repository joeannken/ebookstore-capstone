package com.bookstore.repository;

import com.bookstore.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Used to stop a second order being created for the same cart. */
    boolean existsByCartCartId(Long cartId);
}
