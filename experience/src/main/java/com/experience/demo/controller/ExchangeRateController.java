package com.experience.demo.controller;

import com.experience.demo.dto.ConversionRequest;
import com.experience.demo.dto.ConversionResponse;
import com.experience.demo.service.AuthService;
import com.experience.demo.service.ExchangeRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {
    private final ExchangeRateService exchangeRateService;

    @PostMapping("/convert")
    public Mono<ConversionResponse> convert(
            @Valid @RequestBody ConversionRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = jwt.getClaim(AuthService.GOREST_USER_ID_CLAIM);
        return exchangeRateService.convert(request, userId, jwt.getSubject());
    }
}
