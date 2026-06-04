package com.experience.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {
    private String sourceCurrency;
    private String targetCurrency;
    private BigDecimal rate;
    private BigDecimal originalAmount;
    private BigDecimal convertedAmount;
}