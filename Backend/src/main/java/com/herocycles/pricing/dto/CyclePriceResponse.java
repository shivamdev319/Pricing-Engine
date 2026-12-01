package com.herocycles.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@Getter
public class CyclePriceResponse {
    private Long configurationId;
    private String modelName;
    private LocalDate pricingDate;
    private BigDecimal totalPrice;
    private List<PriceBreakdownItem> breakdown;
}
