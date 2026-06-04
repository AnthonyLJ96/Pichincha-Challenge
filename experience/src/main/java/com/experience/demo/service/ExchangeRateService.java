package com.experience.demo.service;

import com.experience.demo.client.GorestUserClient;
import com.experience.demo.dto.ConversionRequest;
import com.experience.demo.dto.ConversionResponse;
import com.experience.demo.dto.SupportConversionRequest;
import com.experience.demo.exception.ErrorResponse;
import com.experience.demo.exception.ExchangeRateConflictException;
import com.experience.demo.exception.ExchangeRateNotFoundException;
import com.experience.demo.exception.SupportServiceException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {
    private static final Logger logger = LoggerFactory.getLogger(ExchangeRateService.class);

    private final WebClient supportWebClient;
    private final GorestUserClient gorestUserClient;

    public Mono<ConversionResponse> convert(ConversionRequest request, Long userId, String principal) {
        return gorestUserClient.findById(userId)
                .flatMap(user -> {
                    SupportConversionRequest payload = new SupportConversionRequest(
                            user.getName(),
                            request.getSourceCurrency(),
                            request.getTargetCurrency(),
                            request.getAmount()
                    );
                    return supportWebClient.post()
                            .uri("/exchange-rates/convert")
                            .bodyValue(payload)
                            .retrieve()
                            .onStatus(HttpStatusCode::isError, this::mapSupportError)
                            .bodyToMono(ConversionResponse.class);
                });
    }

    private Mono<? extends Throwable> mapSupportError(ClientResponse response) {
        HttpStatusCode status = response.statusCode();
        return response.bodyToMono(ErrorResponse.class)
                .defaultIfEmpty(new ErrorResponse(status.value(), "Support service error", LocalDateTime.now()))
                .map(body -> toException(status, body.getMessage()));
    }

    private RuntimeException toException(HttpStatusCode status, String message) {
        if (status.value() == 404) {
            return new ExchangeRateNotFoundException(message);
        }
        if (status.value() == 409) {
            return new ExchangeRateConflictException(message);
        }
        return new SupportServiceException(message);
    }
}
