package com.ebookstore.dto;

import lombok.*;
import java.math.BigDecimal;

public class BookDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookDTO {
        private Long id;
        private String title;
        private String author;
        private String isbn;
        private BigDecimal price;
        private BigDecimal rating;
        private Integer reviewsCount;
        private Integer stockQuantity;
        private String coverImageUrl;
        private Long categoryId;
        private String categoryName;
        private Long brandId;
        private String brandName;
        private String deliveryEstimateDays;
        private String tentativeDeliveryDate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BookDetailDTO {
        private Long id;
        private String title;
        private String author;
        private String isbn;
        private String description;
        private BigDecimal price;
        private BigDecimal rating;
        private Integer reviewsCount;
        private Integer stockQuantity;
        private String coverImageUrl;
        private Integer publicationYear;
        private Long categoryId;
        private String categoryName;
        private Long brandId;
        private String brandName;
        private String deliveryEstimateDays;
        private String tentativeDeliveryDate;
    }
}
