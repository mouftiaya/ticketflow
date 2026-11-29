package com.ticketflow.bookingservice.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import feign.FeignException;
import feign.Request;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResilienceConfigTest {

    private final EventServiceResilienceProperties props = new EventServiceResilienceProperties(
            10, 5, 50f, Duration.ofSeconds(10), 3, Duration.ofSeconds(4));

    private CircuitBreaker breaker() {
        return CircuitBreaker.of("event-service", ResilienceConfig.circuitBreakerConfig(props));
    }

    private static Request request() {
        return Request.create(Request.HttpMethod.GET, "http://event-service/api/events/1",
                Map.<String, Collection<String>>of(), null, StandardCharsets.UTF_8, null);
    }

    private static void callThatFails(CircuitBreaker cb, RuntimeException failure) {
        assertThatThrownBy(() -> cb.executeSupplier(() -> {
            throw failure;
        })).isSameAs(failure);
    }

    @Test
    void notFoundAnswersAreIgnoredAndNeverOpenTheCircuit() {
        CircuitBreaker cb = breaker();

        for (int i = 0; i < 10; i++) {
            callThatFails(cb, new FeignException.NotFound("not found", request(), null, null));
        }

        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(cb.getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    void circuitStaysClosedBeforeTheMinimumNumberOfCalls() {
        CircuitBreaker cb = breaker();

        for (int i = 0; i < 4; i++) {
            callThatFails(cb, new FeignException.ServiceUnavailable("down", request(), null, null));
        }

        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void circuitOpensAtTheFifthFailureAndRejectsWithoutCallingEventService() {
        CircuitBreaker cb = breaker();
        for (int i = 0; i < 5; i++) {
            callThatFails(cb, new FeignException.ServiceUnavailable("down", request(), null, null));
        }
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        AtomicInteger networkCalls = new AtomicInteger();
        assertThatThrownBy(() -> cb.executeSupplier(networkCalls::incrementAndGet))
                .isInstanceOf(CallNotPermittedException.class);
        assertThat(networkCalls).hasValue(0);
    }
}
