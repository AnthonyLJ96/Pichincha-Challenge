package com.support.demo.service;

import com.support.demo.dto.ConversionRequest;
import com.support.demo.dto.ConversionResponse;
import com.support.demo.dto.ExchangeRateRequest;
import com.support.demo.dto.ExchangeRateResponse;
import com.support.demo.entity.ExchangeAudit;
import com.support.demo.entity.ExchangeRate;
import com.support.demo.exception.ExchangeRateConflictException;
import com.support.demo.exception.ExchangeRateNotFoundException;
import com.support.demo.repository.ExchangeAuditRepository;
import com.support.demo.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {
    private static final Logger logger = LoggerFactory.getLogger(ExchangeRateService.class);

    private static final int RATE_SCALE = 4;
    private static final int AMOUNT_SCALE = 2;

    private final ExchangeRateRepository exchangeRateRepository;
    private final ExchangeAuditRepository exchangeAuditRepository;

    public Mono<ExchangeRateResponse> create(ExchangeRateRequest request) {
        String sourceCurrency = request.getSourceCurrency().toUpperCase();
        String targetCurrency = request.getTargetCurrency().toUpperCase();

        ExchangeRate entity = new ExchangeRate();
        entity.setSourceCurrency(sourceCurrency);
        entity.setTargetCurrency(targetCurrency);
        entity.setRate(request.getRate());
        entity.setActive(true);

        return exchangeRateRepository.save(entity)
                .map(this::toResponse)
                .onErrorMap(
                        DataIntegrityViolationException.class,
                        ex -> pairConflict(sourceCurrency, targetCurrency)
                );
    }

    public Mono<ExchangeRateResponse> update(Long id, ExchangeRateRequest request) {
        String sourceCurrency = request.getSourceCurrency().toUpperCase();
        String targetCurrency = request.getTargetCurrency().toUpperCase();

        return exchangeRateRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new ExchangeRateNotFoundException("We can not find ExchangeRate with id: " + id)
                ))
                .flatMap(existing -> {
                    existing.setSourceCurrency(sourceCurrency);
                    existing.setTargetCurrency(targetCurrency);
                    existing.setRate(request.getRate());
                    return exchangeRateRepository.save(existing);
                })
                .map(this::toResponse)
                .onErrorMap(
                        DataIntegrityViolationException.class,
                        ex -> pairConflict(sourceCurrency, targetCurrency)
                );
    }

    public Mono<ExchangeRateResponse> lookup(String sourceCurrency, String targetCurrency) {
        String source = sourceCurrency.toUpperCase();
        String target = targetCurrency.toUpperCase();

        return exchangeRateRepository.findByUnorderedPair(source, target)
                .switchIfEmpty(Mono.error(
                        new ExchangeRateNotFoundException(
                                "We can not find the exchange rate for sourceCurrency=" + source
                                        + " and targetCurrency=" + target
                        )
                ))
                .flatMap(entity -> {
                    if (!entity.getActive()) {
                        return Mono.error(new ExchangeRateConflictException(
                                "The exchange rate for sourceCurrency=" + source
                                        + " and targetCurrency=" + target + " is inactive"));
                    }
                    BigDecimal effectiveRate = entity.getSourceCurrency().equals(source)
                            ? entity.getRate()
                            : BigDecimal.ONE.divide(entity.getRate(), RATE_SCALE, RoundingMode.HALF_UP);
                    return Mono.just(new ExchangeRateResponse(source, target, effectiveRate, entity.getActive()));
                });
    }

    public Mono<ConversionResponse> convert(ConversionRequest request) {
        return lookup(request.getSourceCurrency(), request.getTargetCurrency())
                .flatMap(rate -> {
                    BigDecimal convertedAmount = request.getAmount()
                            .multiply(rate.getRate())
                            .setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);

                    ExchangeAudit audit = new ExchangeAudit();
                    audit.setUserName(request.getUserName());
                    audit.setOriginalAmount(request.getAmount());
                    audit.setConvertedAmount(convertedAmount);
                    audit.setRate(rate.getRate());
                    audit.setSourceCurrency(rate.getSourceCurrency());
                    audit.setTargetCurrency(rate.getTargetCurrency());
                    audit.setProcessedAt(LocalDateTime.now());

                    return exchangeAuditRepository.save(audit)
                            .thenReturn(new ConversionResponse(
                                    rate.getSourceCurrency(),
                                    rate.getTargetCurrency(),
                                    rate.getRate(),
                                    request.getAmount(),
                                    convertedAmount
                            ));
                });
    }

    private ExchangeRateResponse toResponse(ExchangeRate entity) {
        return new ExchangeRateResponse(
                entity.getSourceCurrency(),
                entity.getTargetCurrency(),
                entity.getRate(),
                entity.getActive()
        );
    }

    private ExchangeRateConflictException pairConflict(String sourceCurrency, String targetCurrency) {
        return new ExchangeRateConflictException(
                "We already have this exchange rate stored. sourceCurrency = " + sourceCurrency
                        + " targetCurrency = " + targetCurrency
        );
    }
}
