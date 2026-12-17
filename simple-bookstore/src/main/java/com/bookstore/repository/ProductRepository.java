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
