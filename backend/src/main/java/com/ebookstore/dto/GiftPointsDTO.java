package com.ebookstore.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftPointsDTO {
    private Integer pointsBalance;
    private BigDecimal pointsRate;
    private BigDecimal maxRedeemableValue;
}
