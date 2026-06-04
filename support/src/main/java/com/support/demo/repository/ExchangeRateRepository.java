package com.support.demo.repository;

import com.support.demo.entity.ExchangeRate;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface ExchangeRateRepository extends ReactiveCrudRepository<ExchangeRate, Long> {

    @Query("SELECT * FROM exchange_rate " +
           "WHERE (source_currency = :a AND target_currency = :b) " +
           "   OR (source_currency = :b AND target_currency = :a)")
    Mono<ExchangeRate> findByUnorderedPair(String a, String b);
}
