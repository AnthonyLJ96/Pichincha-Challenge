package com.support.demo.repository;

import com.support.demo.entity.ExchangeAudit;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface ExchangeAuditRepository extends ReactiveCrudRepository<ExchangeAudit, Long> {
}
