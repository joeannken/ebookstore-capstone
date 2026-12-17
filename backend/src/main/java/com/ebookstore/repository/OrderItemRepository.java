package com.ebookstore.repository;

import com.ebookstore.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query("SELECT DISTINCT oi.book.category.id FROM OrderItem oi WHERE oi.order.user.id = :userId")
    List<Long> findPurchasedCategoryIdsByUserId(@Param("userId") Long userId);
}
