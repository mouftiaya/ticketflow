package com.ticketflow.bookingservice.config;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EventServiceResilienceProperties.class)
public class ResilienceConfig {

    // The Feign client of event-service is the only circuit breaker of this service,
    // so the thresholds are applied as the default configuration.
    @Bean
    Customizer<Resilience4JCircuitBreakerFactory> eventServiceBreaker(EventServiceResilienceProperties p) {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(circuitBreakerConfig(p))
                .timeLimiterConfig(TimeLimiterConfig.custom().timeoutDuration(p.timeLimit()).build())
                .build());
    }

    // A 404 (NotFound) or a 400 (BadRequest) is a business answer, not a failure of event-service:
    // Resilience4j ignores them, so they neither count as a failure nor as a success.
    static CircuitBreakerConfig circuitBreakerConfig(EventServiceResilienceProperties p) {
        return CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(p.slidingWindowSize())
                .minimumNumberOfCalls(p.minimumNumberOfCalls())
                .failureRateThreshold(p.failureRateThreshold())
                .waitDurationInOpenState(p.waitInOpenState())
                .permittedNumberOfCallsInHalfOpenState(p.permittedCallsInHalfOpenState())
                .ignoreExceptions(FeignException.NotFound.class, FeignException.BadRequest.class)
                .build();
    }
}
