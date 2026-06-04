package com.support.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRequest {
    @NotBlank
    private String userName;

    @NotBlank
    @Size(min = 3, max = 3)
    private String sourceCurrency;

    @NotBlank
    @Size(min = 3, max = 3)
    private String targetCurrency;

    @NotNull
    @DecimalMin(value = "0", inclusive = false)
    private BigDecimal amount;
}
