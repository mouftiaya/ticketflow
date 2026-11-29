package com.ticketflow.bookingservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * HTTP client for event-service. The name is the spring.application.name registered in Eureka;
 * there is no url attribute so that Eureka and LoadBalancer resolve it. The call does not go
 * through the Gateway.
 */
@FeignClient(name = "event-service")
public interface EventClient {

    @GetMapping("/api/events/{id}")
    EventView getById(@PathVariable("id") Long id);
}
