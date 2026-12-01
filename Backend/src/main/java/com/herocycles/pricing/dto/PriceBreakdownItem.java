package com.herocycles.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class PriceBreakdownItem {
    private String partName;
    private String category;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
}
