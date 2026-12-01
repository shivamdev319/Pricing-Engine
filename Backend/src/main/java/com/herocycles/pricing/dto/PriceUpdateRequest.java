package com.herocycles.pricing.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
@Getter
@Setter
public class PriceUpdateRequest {
    private BigDecimal price;
    private LocalDate effectiveFrom;
}
