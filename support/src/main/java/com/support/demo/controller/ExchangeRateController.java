package com.support.demo.controller;

import com.support.demo.dto.ConversionRequest;
import com.support.demo.dto.ConversionResponse;
import com.support.demo.dto.ExchangeRateRequest;
import com.support.demo.dto.ExchangeRateResponse;
import com.support.demo.service.ExchangeRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {
    private final ExchangeRateService exchangeRateService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ExchangeRateResponse> create(@Valid @RequestBody ExchangeRateRequest request) {
        return exchangeRateService.create(request);
    }

    @PutMapping("/{id}")
    public Mono<ExchangeRateResponse> update(@PathVariable Long id, @Valid @RequestBody ExchangeRateRequest request) {
        return exchangeRateService.update(id, request);
    }

    @GetMapping("/{sourceCurrency}/{targetCurrency}")
    public Mono<ExchangeRateResponse> lookup(
            @PathVariable String sourceCurrency,
            @PathVariable String targetCurrency
    ) {
        return exchangeRateService.lookup(sourceCurrency, targetCurrency);
    }

    @PostMapping("/convert")
    public Mono<ConversionResponse> convert(@Valid @RequestBody ConversionRequest request) {
        return exchangeRateService.convert(request);
    }
}
