package com.ebookstore.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 120)
    private String author;

    @Column(nullable = false, unique = true, length = 30)
    private String isbn;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal rating = BigDecimal.valueOf(4.5);

    @Column(nullable = false)
    @Builder.Default
    private Integer reviewsCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer stockQuantity = 50;

    @Column(length = 300)
    private String coverImageUrl;

    private Integer publicationYear;

    @Column(length = 60)
    @Builder.Default
    private String deliveryEstimateDays = "2-3 Business Days";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @Transient
    public String getTentativeDeliveryDate() {
        return LocalDate.now().plusDays(3).format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }
}
