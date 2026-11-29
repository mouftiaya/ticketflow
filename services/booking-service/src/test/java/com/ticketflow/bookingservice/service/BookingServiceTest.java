package com.ticketflow.bookingservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.ticketflow.bookingservice.clients.EventClient;
import com.ticketflow.bookingservice.clients.EventView;
import com.ticketflow.bookingservice.dto.BookingRequest;
import com.ticketflow.bookingservice.dto.BookingResponse;
import com.ticketflow.bookingservice.exceptions.BookingRuleException;
import com.ticketflow.bookingservice.exceptions.ResourceNotFoundException;
import com.ticketflow.bookingservice.exceptions.UpstreamUnavailableException;
import feign.FeignException;
import feign.Request;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    EventClient eventClient;

    @InjectMocks
    BookingService service;

    private static EventView event(int capacity) {
        return new EventView(1L, "Spring Concert", "Casablanca", "Mohammed V Theatre",
                Instant.parse("2027-03-20T19:00:00Z"), new BigDecimal("250.00"), capacity);
    }

    private static Request request() {
        return Request.create(Request.HttpMethod.GET, "http://event-service/api/events/1",
                Map.<String, Collection<String>>of(), null, StandardCharsets.UTF_8, null);
    }

    @Test
    void createReturnsPendingBookingWhenEventExists() {
        when(eventClient.getById(1L)).thenReturn(event(500));

        BookingResponse booking = service.create(new BookingRequest(7L, 1L, 2));

        assertThat(booking.status()).isEqualTo("PENDING");
        assertThat(booking.eventTitle()).isEqualTo("Spring Concert");
        assertThat(booking.quantity()).isEqualTo(2);
    }

    @Test
    void createThrowsNotFoundWhenEventDoesNotExist() {
        when(eventClient.getById(99L))
                .thenThrow(new FeignException.NotFound("not found", request(), null, null));

        assertThatThrownBy(() -> service.create(new BookingRequest(7L, 99L, 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createThrowsUnavailableWhenEventServiceFails() {
        when(eventClient.getById(1L))
                .thenThrow(new FeignException.ServiceUnavailable("down", request(), null, null));

        assertThatThrownBy(() -> service.create(new BookingRequest(7L, 1L, 1)))
                .isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void createThrowsUnavailableWhenCircuitIsOpen() {
        when(eventClient.getById(1L)).thenThrow(
                CallNotPermittedException.createCallNotPermittedException(CircuitBreaker.ofDefaults("event-service")));

        assertThatThrownBy(() -> service.create(new BookingRequest(7L, 1L, 1)))
                .isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void createRejectsQuantityAboveCapacity() {
        when(eventClient.getById(1L)).thenReturn(event(10));

        assertThatThrownBy(() -> service.create(new BookingRequest(7L, 1L, 11)))
                .isInstanceOf(BookingRuleException.class);
    }
}
